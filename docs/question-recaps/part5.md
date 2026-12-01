# Recap: corrections and level for Part 5 (Incomplete Sentences)

## Target level
- Realistic TOEIC level: A2 to C1, mostly B1/B2 (updated 2026-12-01, see the last section). The earlier C1 target was too hard.

## Problems in the previous B1 corpus
- Too much basic grammar: simple passive, common prepositions, quantifiers.
- Vocabulary too common. Missing business vocabulary at TOEIC level (finance, contracts, HR, logistics, regulation).
- Ungrammatical distractors that are easy to eliminate (e.g. p5-087 "is process", p5-115 "has read to"). Each distractor must be grammatically possible in some other reading of the sentence.

## Rules for new questions
1. Test what makes candidates succeed on the TOEIC: subjunctive after verbs of request or recommendation, reduced participle clauses, complex connectors (notwithstanding, provided that, in lieu of, given that), inversion, word forms (noun/adjective/adverb derivation), collocations, fixed phrasal verbs and prepositions.
2. All four choices must be plausible: same part of speech, same register, and each correct in some other sentence. Only one fits here.
3. Length: the four choices have about the same length (within 1 word when they are the same kind). The correct answer must not be the longest.
4. Answer position: balanced across A, B, C and D.
5. Only one defensible answer. Re-read each item looking for a second choice that works (e.g. "valued" vs "valuable" in p6-084 shows the trap).
6. Sentence of 9 to 15 words, business context, one blank.
7. Explanation in English: state the rule and why the other three fail.
8. Category: `grammar` or `vocabulary`, with the exact label (p6-095 shows a label can be wrong).

## What to remove or rewrite
- B1-level questions in the current corpus, and any question whose correct answer is clearly the longest.
- The validation (`dart run tool/validate_questions.dart`) must stay green.

## Second C1 pass (2026-11-28)
- A level audit found the bank mostly B2 with few real C1 items. 185 of the 574 questions were removed: B1/B2 grammar (basic gerund/infinitive patterns, simple tenses, `no sooner` repeats, comparatives), items with malformed distractors (`curbed to`, `lodged in`, `siezed`), homophone gimmicks (`gauge/gauze/gaze`) and items with a second defensible answer (`held to the view`, `not until` vs `only after`).
- 10 items were repaired (malformed distractor replaced, explanation updated).
- 177 new C1 questions were added (ids p5-2001 and above): 190 grammar and 376 vocabulary in total. Every new item was solved blind by an independent reviewer; items with a double key or a trivial form were dropped. Next free id: p5-2200.
- Explanations name the words instead of referring to option positions, since choices are shuffled at draw time.
- Length bias check: in all 566 questions, the correct answer is never the only longest or only shortest choice.
- Known gap: grammar is about a third of the bank, less than on the real test. Add grammar items first next time (inversion, mandative subjunctive, reduced clauses, word forms with long derived nouns).

## Grammar rebalance (2026-11-28)
- The previous pass left 190 grammar and 376 vocabulary questions. 161 new C1 grammar questions were added (ids p5-2201 and above, lots 16 to 19), giving 351 grammar and 376 vocabulary, close to the real test mix.
- Topics: word forms, prepositions and fixed phrases, determiners and pronouns, tense and modal forms, conditionals and subjunctive, non-finite clauses, connectors, relative and noun clauses, inversion, correlatives and agreement.
- Each item was solved blind by an independent reviewer. Items with a second defensible answer, near-duplicates and trivially easy items were dropped (about 20% of the 200 drafted).
- Choice lengths are no longer equalised: the new items keep natural lengths and no tie was engineered. The README rule now asks for the correct answer to be strictly longest or strictly shortest in at most about a quarter of items each.
- Next free id: p5-2400.

## Haiku audit follow-up (2026-11-29)
- 55 questions with rare or legalistic answers were removed (ab initio, pari passu, subrogation, severalty-style items), plus 8 more flagged by the blind review (double keys, insurance-only senses).
- 109 vocabulary items had look-alike or shared-prefix distractors (temper/tender/tamper/taper, flags/flaps). Their distractors were rewritten as plausible choices from the same field of meaning, then solved blind again; 5 items with no good alternative were dropped.
- 154 new questions were added (ids p5-2401 and above): grammar (word forms, prepositions, tenses, conditionals, non-finite clauses) and vocabulary on business travel, meetings, purchasing, recruitment, customer service, catering and marketing.
- Of the 180 drafted new items, 26 were dropped after the blind review (rare words, double keys, B1 level) and 30 more to avoid worsening the length bias.
- Bank is now 783 questions (415 grammar, 368 vocabulary). The correct answer is at an extreme length (ties included) in 53% of the bank, down from 55%.
- Next free id: p5-2600.

## Simplification (2026-12-01)
- Feedback: Part 5 was far too hard (niche vocabulary, convoluted sentences). The C1-minimum rule is replaced by a realistic mix of A2 to C1, mostly B1/B2, with everyday business vocabulary.
- 668 questions with rare words, legal or financial jargon, inversion or other heavy structures were removed. 115 clear B2 questions were kept.
- 396 new short questions were written (ids p5-2600 and above): common grammar (tenses, prepositions, word forms, conjunctions, relative clauses, gerund/infinitive) and everyday office, travel and customer-service vocabulary.
- Bank is now 511 questions (286 grammar, 225 vocabulary); the correct answer is spread evenly over the four positions. Explanations never refer to option positions.
- Next free id: p5-3000.

## Evaluation against the writing guide (2026-12-01)
- Read all items: level mostly B1/B2 and close to the real TOEIC mix, but a rough estimate puts about 35 to 40% at A2/B1 (target 25%) and 10 to 15% at C1 (target at most 20%). Next pass: add B2 and C1 items.
- Removed p5-2634 (double key: `almost` and `just` both fit). Rewrote distractors of p5-1330 (`in view` to `in favour`) and p5-2855 (`grateful for` to `gratifying`).
- Checks: 510 items, answer positions A 116, B 131, C 134, D 129; strictly longest 15%, strictly shortest 9%; no explanation names a position.
- Rules now live in [docs/question-writing-guide.md](../question-writing-guide.md). Sentence length is 6 to 18 words, as the bank uses.

## Rebalance toward B2 (2026-12-01, second pass)
- Reading the whole bank again, the 2026-12-01 simplification left far more easy items than the first estimate said: about 250 of the 396 short items were basic A1/A2 prepositions, agreement and common-word vocabulary.
- 249 of those easy items (126 grammar, 123 vocabulary) were replaced by new items (ids p5-3000 to p5-3248), placed in the same lots. Same category as the item replaced, so the bank stays at 285 grammar and 225 vocabulary.
- New grammar items: word forms, fixed prepositions, phrasal verbs, tenses and conditionals, reduced clauses, gerund/infinitive patterns, relative pronouns, comparative structures and a few inversions and subjunctives. New vocabulary items: business collocations and verbs (finance, HR, logistics, marketing, customer service, IT, travel). No rare words, no look-alike spellings, no contract jargon.
- About 146 easy items were kept on purpose (everyday prepositions, simple tenses, basic word forms).
- Reading estimate of the level mix (not a measured count): A2/B1 about 25%, B2 about 58%, C1 about 17%. Answer positions A 128, B 127, C 129, D 126.
- Every new item was solved blind by an independent reader; items with a second defensible answer were fixed.
- Next free id: p5-3249.

## Audit follow-up (2026-12-01, third pass)
- Haiku evaluation of the rebalanced bank asked for: fewer shared-prefix distractors, C1 closer to 10 to 15%, a re-check of p5-3006 and a lower longest-answer rate.
- Rewrote the distractors of about 50 new vocabulary items so that at most two choices share a prefix without a meaning link (for example upgrade, enforcement, equipped, setback). Where the distractor set made a second answer defensible, the set was changed again.
- Replaced 11 niche C1 items (consignment, entail, endorse, undertake, undercut, forge, incur and the inversions `Only after`, `Seldom`, `Rarely`, `whoever`) with common B2 items.
- p5-3006: the distractors now describe actions a survey cannot do (admires, assumes, recommends).
- Strictly longest correct answer: 21.6% before, 15.9% after. Strictly shortest: 8.6%.
- Reading estimate of the level mix, not a measured count: A2/B1 about 25%, B2 about 62%, C1 about 13%.
- Every modified item was solved blind again by an independent reader.

## Look-alike distractors (2026-12-01, fourth pass)
- Rewrote the distractors of 10 older items that had visually similar spellings (p5-1733, 2727, 2760, 2766, 2855, 2869, 2872, 2903, 2906, 2972). Real word families such as expect/expected/expectation are kept, since they are normal in Part 5. Each item was solved blind again; none has a second defensible answer.
