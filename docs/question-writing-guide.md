# Question writing and correction guide

Reusable rules for writing and correcting the question banks (Parts 5, 6, 7 and word cards). Use it for every new item and every fix. The part READMEs link here and keep only their own schema details.

## 1. Target level

The app prepares for the real TOEIC Reading test. Items must look and feel like it.

| Level (CEFR) | Share of a bank | What it looks like |
|---|---|---|
| A2 / B1 | about 25% | Everyday office grammar and vocabulary, short sentences |
| B2 | about 55% | Most real TOEIC items: collocations, phrasal verbs, connectors, word forms, common business words |
| C1 | at most about 20%, ideally 10 to 15% | Harder grammar or precise vocabulary, still common in business mail and reports |

Rules that keep the level right:
- Common business vocabulary only: office, travel, meetings, purchasing, recruitment, customer service, marketing, finance basics (budget, invoice, revenue).
- No niche idioms, no Latin or legal jargon, no rare words (`bulwark`, `ab initio`, `severalty`, `prudish`).
- Contracts, insurance, law and finance stay a small share of the bank.
- No inversion, stacked clauses or formal subjunctive that needs a second reading, unless the item is a deliberate C1 item.
- One calculation at most, and only if it is a single operation.
- A candidate must never feel the item is a vocabulary quiz or a trick.

Check the mix by reading the bank, then write the estimate in the recap (`docs/question-recaps/partN.md`). Do not state a level you did not check.

## 2. What to test

- **Part 5, grammar (about 50%)**: tenses, passive, modals, conditionals, gerund vs infinitive, prepositions, relative pronouns, connectors, word forms (noun, adjective, adverb), comparatives, quantifiers, reflexive and object pronouns.
- **Part 5, vocabulary (about 50%)**: words a professional meets often in the business areas above, and collocations (`make a decision`, `place an order`, `fill out a form`).
- **Part 6 and 7**: follow the part README and the TOEIC formats. Text messages and online chats are real Part 7 formats and are allowed there (single document, 2 to 4 questions). Never use them in Part 6.

## 3. Choices

1. Four choices, exactly one correct. Re-read each item and look for a second choice that works. If one does, change the sentence or drop the item.
2. The three wrong choices are real words of the same field and the same part of speech. Each one is correct in some other sentence and fails here through collocation, preposition, tense or exact meaning.
3. No look-alike spellings (`temper / tender / tamper / taper`), no shared-prefix sets, no nonsense words, no ungrammatical distractor that is easy to eliminate.
4. **No length bias.** Choices keep natural lengths. Never pad or trim them, and never engineer ties to hide the answer. Across a bank, the correct answer is strictly the longest in at most about 15 to 25% of items and strictly the shortest in at most about 10 to 25%.
5. **Balanced position**: across a lot the correct answer falls about 25% on each of A, B, C and D. Shuffle answers with a script after writing, and only when no explanation refers to a position (see section 4).
6. **Never** write a choice that is the same as another with a suffix or preposition added (`grateful / grateful for`), or two choices that differ only by a letter.

## 4. Explanations (English)

- State the rule or meaning tested, then say why the other three fail, by naming the words.
- **Never** refer to an option position or letter (`the first option`, `choice B`, `the second one`). Choices are shuffled at draw time. Words like `First conditional` are fine because they name a rule.
- One to three short sentences. No restating the sentence.

## 5. Sentences

- 6 to 18 words, one natural workplace context, one blank `___` (exactly three underscores).
- No duplicate sentences, no duplicate answers in the same context.

## 6. Fields and categories

- `category`: `grammar` or `vocabulary`, exact label. Check the label after writing (a label can be wrong).
- `id`: unique across all lots, never reused, never changed. Take the next free id from the highest existing one.
- The JSON shape is in `docs/QUESTION_FORMAT.md` and the part README.

## 7. Writing process (what worked)

1. Write items in batches of about 10 to 40 per agent, from this guide.
2. Run the automatic checks: 4 choices, distinct choices, one `___`, id unique, answer index 0 to 3, length rule, no position words in explanations.
3. Run a **blind solve**: a separate reader sees the sentence and the four choices without the key and picks one. Drop or fix any item where the reader hesitates or finds a second defensible answer.
4. Shuffle answer positions to about 25% each.
5. Run `dart run tool/validate_questions.dart` (CI runs it on every PR). If Dart is not available, the same checks in a script are enough for review, and CI is the final check.

## 8. Correction checklist (for existing items)

- Double key (two choices fit): rewrite the sentence or replace the distractor. Edit the choice text only, not the id.
- Too hard or too easy for the target mix: rewrite the item, or remove it if it cannot be fixed.
- Rare word or jargon: replace the answer with a common word or drop the item.
- Explanation names a position: rewrite it to name the words.
- Wrong category label: fix the label.

## 9. Recent state (2026-12-01)

Part 5 was evaluated against this guide, then rebalanced: 249 easy A1/A2 items were replaced by B2 items (a few C1). The bank has 510 items (285 grammar, 225 vocabulary). Reading estimate, not a measured count: A2/B1 about 25%, B2 about 62%, C1 about 13%. Answers are A 128, B 127, C 129, D 126. No explanation names a position. The next pass should check the mix with an independent audit before adding more items. Do the same level check on Parts 6 and 7 and the word cards.

Part 7 got the same pass (2026-12-01): 181 sets, 618 questions, details in `docs/question-recaps/part7.md`.
