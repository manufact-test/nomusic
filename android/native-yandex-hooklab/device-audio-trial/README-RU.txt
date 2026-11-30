CELIKOM A1 — BETA67 NAV87 · Honor 50 · 30.11.2026

Только диагностика ОРИГИНАЛЬНОГО плеера Яндекс Музыки; подмена CELIKOM не подключена, второго плеера нет. Звук оригинальный.

BETA66 доказала: одна целевая epoch имеет Source-qualified factory, original child, period prepare, original Exo OPEN и positive READ. Но перед второй setter epoch слабые ссылки на первую Source и Album стали WEAK_LOST, поэтому наш read-only фильтр ошибочно перестал считать события второго Source. У original child вход Album — WRAPPER_TOKEN_ONLY, link.album недоступен. У current creator в первой epoch Source и Album совпали по точным ссылкам; это не подтверждает Album самого child.

BETA67 учитывает источник по ЖИВОЙ точной ссылке Source и не считает уже GC-собранную старую weak reference живым совпадением. Два ЖИВЫХ одинаковых Source остаются неоднозначными. Новые поля SOURCE_JOIN_EXPIRED_PRIOR_PROBES, SOURCE_JOIN_LIVE_PRIOR_PROBES и SOURCE_CREATOR_CHILD_ORDER покажут происхождение и порядок; Stage S01–S08 не меняются, S02/S08 не продвигаются, SOURCE_FIRST NOT_CONNECTED, alternate seek NOT_VERIFIED.

Установить только ПОВЕРХ BETA66 без потери данных. Запустить CELIKOM, прослушать начало «Как в 2010», перемотать вперёд и назад, Next и вернуться. Экспортировать один приватный TXT. Ожидается исходная песня, seek альтернативы не тестируется.

Сохранить BETA56–66, черновики не публиковать. Не менять main/stable/Windows/OTA/backend/архивы.