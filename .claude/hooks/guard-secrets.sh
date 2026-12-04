#!/usr/bin/env bash
# ---------------------------------------------------------------------------
#  guard-secrets.sh — PreToolUse-хук: блокирует `git commit`, если в git-индексе
#  лежат секреты (.env, приватные ключи, сертификаты, credentials.json,
#  корневой config.json).
#
#  ПРИНЦИП. Гарантия здесь ПРОГРАММНАЯ, а не промпт-запрет. Правило «не коммитить
#  ключи» записано в CLAUDE.md, но правило в тексте — это просьба: агент может его
#  не прочитать, вытеснить из контекста или просто ошибиться. Хук читает РЕАЛЬНЫЙ
#  git-индекс (`git diff --cached --name-only`), а не текст команды, поэтому его
#  не обмануть формулировкой вроде `git add . && git commit -m "..."`.
#
#  ЗАЧЕМ. Ключи проекта живут в ~/.adventai/config.json, вне репозитория. Но один
#  неудачный `git add .` внутри репо — и секрет уезжает в историю навсегда:
#  `git rm --cached` уже не уберёт его из прошлых коммитов.
#
#  FAIL-OPEN. Вне git-репозитория, при пустом индексе и при ЛЮБОЙ ошибке хук
#  завершается кодом 0 и молчит — коммит разрешён. Хук страхует от промаха, но не
#  имеет права ломать работу: сломанный страж хуже отсутствующего.
#
#  Вход:  JSON события PreToolUse на stdin (нужно поле .tool_input.command).
#  Выход: при находке — JSON с permissionDecision=deny; иначе ничего.
#         Код возврата ВСЕГДА 0 (решение передаётся через JSON, не через exit).
#
#  Ручная проверка:
#    echo '{"tool_input":{"command":"git commit -m x"}}' | bash .claude/hooks/guard-secrets.sh
#
#  ЗАМЕТКА ДЛЯ ПРАВЩИКА: в этом файле намеренно нет литеральных пар обратных
#  слэшей — они не переживают часть редакторов и пайплайнов. Обратный слэш
#  собирается из кода символа: printf '\134' в bash, sprintf("%c", 92) в awk.
# ---------------------------------------------------------------------------

# Fail-open одной строкой: чем бы ни кончился скрипт — код возврата 0.
trap 'exit 0' EXIT

set -uo pipefail

BS=$(printf '\134')     # обратный слэш
DQ='"'                  # двойная кавычка
NL_ESC="${BS}n"         # два символа: слэш + n, то есть перевод строки внутри JSON

# --- Маски секретов ---------------------------------------------------------
# Держать синхронно с разделом «БЕЗОПАСНОСТЬ» в .gitignore.
# .gitignore защищает от случайного `git add`, этот хук — последний рубеж,
# когда файл уже в индексе (например, добавлен через `git add -f`).

is_secret() {
    local path=$1
    local base=${path##*/}

    case "$base" in
        .env | .env.*)      return 0 ;;  # .env, .env.local, .env.production
        *.key | *.pem)      return 0 ;;  # приватные ключи, сертификаты
        *.p12 | *.pfx)      return 0 ;;  # хранилища ключей PKCS#12
        id_rsa*)            return 0 ;;  # id_rsa, id_rsa.pub, id_rsa_backup
        credentials.json)   return 0 ;;
    esac

    # config.json — только в корне репозитория: это форма файла с ключами
    # приложения. Вложенные config.json (модули, ресурсы, тестовые данные)
    # легальны и блокироваться не должны.
    [ "$path" = "config.json" ] && return 0

    return 1
}

# --- Экранирование строки для JSON (jq в Git Bash под Windows нет) -----------
json_escape() {
    local s=$1
    s=${s//"$BS"/"$BS$BS"}
    s=${s//"$DQ"/"$BS$DQ"}
    printf '%s' "$s"
}

# --- 1. Читаем событие ------------------------------------------------------
payload=$(cat)
[ -n "$payload" ] || exit 0

# Достаём .tool_input.command. Payload может быть многострочным, а awk работает
# построчно — склеиваем в одну строку. Escape-последовательности разворачиваем
# вручную: \n, \t, \r превращаем в пробел, чтобы границы токенов не слиплись.
command_line=$(
    printf '%s' "$payload" | tr -d '\n\r' | awk '
    {
        BS = sprintf("%c", 92)
        DQ = sprintf("%c", 34)
        key = DQ "command" DQ
        p = index($0, key)
        if (p == 0) exit
        rest = substr($0, p + length(key))
        q = index(rest, DQ)                 # открывающая кавычка значения
        if (q == 0) exit
        rest = substr(rest, q + 1)
        out = ""
        n = length(rest)
        for (i = 1; i <= n; i++) {
            c = substr(rest, i, 1)
            if (c == BS) {
                i++
                e = substr(rest, i, 1)
                if (e == "n" || e == "t" || e == "r") out = out " "
                else out = out e
                continue
            }
            if (c == DQ) break              # закрывающая кавычка значения
            out = out c
        }
        print out
    }'
)
[ -n "$command_line" ] || exit 0

# --- 2. Это вообще `git commit`? -------------------------------------------
# Ловим и компаунды (`git add . && git commit -m "..."`), и промежуточные
# аргументы (`git -C path commit`). Разделители ; & | обрывают перебор токенов,
# поэтому `git log && echo commit` под шаблон не попадёт. Хвост [^[:alnum:]_-]
# отсекает однокоренные подкоманды вроде `git commit-graph`.
GIT_COMMIT_RE='(^|[^[:alnum:]_.-])git([[:space:]]+[^[:space:];&|]+)*[[:space:]]+commit([^[:alnum:]_-]|$)'
printf '%s' "$command_line" | grep -Eq "$GIT_COMMIT_RE" || exit 0

# `git commit -a` / `-am` / `--all` берёт в коммит изменённые отслеживаемые файлы
# в обход индекса — для такой команды смотрим и рабочее дерево тоже.
commit_all=0
if printf '%s' "$command_line" \
    | grep -Eq '(^|[[:space:]])(-[[:alnum:]]*a[[:alnum:]]*|--all)([[:space:]]|$)'; then
    commit_all=1
fi

# --- 3. Смотрим реальный индекс, а не текст команды -------------------------
git rev-parse --git-dir >/dev/null 2>&1 || exit 0   # не git-репозиторий → fail-open

collect_paths() {
    git diff --cached --name-only -z 2>/dev/null
    [ "$commit_all" = 1 ] && git diff --name-only -z 2>/dev/null
    return 0
}

# -z + read -d '' — имена с пробелами и кириллицей не разваливаются, и git не
# оборачивает их в кавычки (core.quotepath). Подстановка процесса, а не пайп:
# цикл должен выполняться в текущей оболочке, иначе массив потеряется.
found=()
seen=""
while IFS= read -r -d '' path; do
    [ -n "$path" ] || continue
    if is_secret "$path" && [[ "$seen" != *"|$path|"* ]]; then
        seen="$seen|$path|"
        found+=("$path")
    fi
done < <(collect_paths)

[ ${#found[@]} -gt 0 ] || exit 0    # индекс пуст или чист → fail-open

# --- 4. Находка: формулируем отказ -----------------------------------------
# Собираем сразу в виде JSON-строки: переводы строк как двухсимвольные \n,
# пути пропускаем через json_escape (кавычки и слэши в именах файлов).
reason="Коммит заблокирован: в git-индексе секреты (${#found[@]} шт.)."
for p in "${found[@]}"; do
    reason="$reason$NL_ESC  - $(json_escape "$p")"
done

reason="$reason$NL_ESC$NL_ESC""Убери их из индекса:"
for p in "${found[@]}"; do
    reason="$reason$NL_ESC  git restore --staged $(json_escape "$p")"
done

reason="$reason$NL_ESC$NL_ESC""Ключи и секреты живут в ~/.adventai/config.json или в переменных"
reason="$reason окружения — в репозитории их быть не должно (CLAUDE.md, раздел «Правила»)."
reason="$reason Если файл попал в индекс случайно, добавь его маску в .gitignore."
reason="$reason Если это ложное срабатывание — скажи об этом пользователю и дождись"
reason="$reason явного подтверждения. Сам хук не обходи."

printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"deny","permissionDecisionReason":"%s"}}\n' \
    "$reason"

exit 0
