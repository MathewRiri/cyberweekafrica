# FAQ & Event Assistant implementation

## Experience

The existing Assistant bottom destination now hosts an in-app local FAQ/Event Assistant. It presents a welcome message, verified starter prompts, distinct user/assistant bubbles, source labels, optional follow-up chips and contextual actions. The input supports multiline text, keyboard send, automatic scrolling and a new-conversation action. Chat turns remain in Compose memory; leaving the Assistant or starting a new conversation clears them. No question is transmitted or stored as history.

## Knowledge and reuse

`AssistantKnowledgeSource` adapts the existing agenda, speaker and partner loaders and receives the Exhibition Centre's Room-backed exhibitor rows. Programme answers use existing `AgendaSession` IDs, titles, dates, published time strings, attribution and source page. Speaker answers use existing directory profiles/captions and only explicitly related session IDs. Partner answers use the existing shared partner catalogue. Networking answers use the same programme-title `network` filter as the Social feature. Exhibition answers use the existing directory inventory and the published stamp note. Event overview, theme, venue and general arrangement facts are small source-attributed entries from brochure pages 1-2, 18 and 19; no separate FAQ file was found.

## Matching and confidence

`AssistantRepository` and `AssistantMatcher` normalize case/diacritics and punctuation; recognize event, agenda, day, speaker, partner/sponsor, exhibition and networking intents; check exact speaker and partner names; match session keywords, source attributions, times and day wording; and return concise results. Exact facts/entities, supported day lists, and explicit source matches are high confidence. Keyword-ranked programme matches are medium confidence. Unknown questions, unavailable catalogues, ticket/registration/contact details not present in the source, and unsupported venue details receive a low-confidence fallback instead of an invented answer.

Answers provide a source category and page references where available, plus an optional action to the exact Agenda session, speaker profile/directory, partner directory, Exhibition Centre, or Social/Networking destination. Friday's printed out-of-order/overlapping 11:15 entries and uncertain speaker captions are called out rather than reconciled by the matcher.

## AI boundary

This is deterministic local search and FAQ matching. It does not call OpenAI or another model, make network requests, simulate generated text, use API keys, or claim to contact event organisers. The matcher/repository boundary can later be replaced behind the existing response/action interface if a separately approved service is designed.
