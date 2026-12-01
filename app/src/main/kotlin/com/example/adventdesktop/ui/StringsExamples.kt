package com.example.adventdesktop.ui

import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.Tr

/**
 * Примеры в полях ввода инженерных панелей (`exampleText("…")`) и запросы-заглушки, которые панель
 * подставляет сама. Это не подписи, а ДАННЫЕ: пример уходит модели или MCP-серверу как есть, поэтому
 * переведён по смыслу — на том языке, на котором человек продолжит печатать.
 */
internal val STRINGS_EXAMPLES: Catalog = mapOf(
    // --- «Инструменты MCP» ---
    "Испания" to Tr("Spain", "España"),
    "Россия" to Tr("Russia", "Rusia"),
    "туризм" to Tr("tourism", "turismo"),
    "Испания туристическая виза для граждан России: документы, сборы, сроки" to Tr(
        "Spain tourist visa for Russian citizens: documents, fees, processing times",
        "España visado de turismo para ciudadanos rusos: documentos, tasas, plazos",
    ),

    // --- «Коннекторы агента» ---
    "Какие документы я уже приложил?" to Tr("Which documents have I already attached?", "¿Qué documentos he adjuntado ya?"),

    // --- «Индексация знаний (RAG)» ---
    "Сколько дней можно находиться в Шенгене?" to
        Tr("How many days can I stay in the Schengen area?", "¿Cuántos días se puede permanecer en el espacio Schengen?"),
    "Как оформить визу для экспедиции на Северный полюс?" to
        Tr("How do I get a visa for an expedition to the North Pole?", "¿Cómo se tramita un visado para una expedición al Polo Norte?"),

    // --- «Локальная LLM» и HTTP-сервис ---
    "Кратко: что такое шенгенская виза?" to Tr("Briefly: what is a Schengen visa?", "En breve: ¿qué es un visado Schengen?"),
    "Гражданин РФ едет в Германию на 7 дней с целью туризма. Какие ключевые документы нужны на шенгенскую визу?" to Tr(
        "A Russian citizen is travelling to Germany for 7 days as a tourist. Which key documents are needed for a Schengen visa?",
        "Un ciudadano ruso viaja a Alemania 7 días por turismo. ¿Qué documentos clave hacen falta para el visado Schengen?",
    ),
    "Что такое шенгенская виза? Одним предложением." to
        Tr("What is a Schengen visa? In one sentence.", "¿Qué es un visado Schengen? En una sola frase."),
    "Документ №{0} на визу, одной строкой." to
        Tr("Visa document no. {0}, in one line.", "Documento n.º {0} para el visado, en una línea."),
)
