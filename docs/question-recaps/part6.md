# Recap: corrections and level for Part 6 (Text Completion)

## Current state (2026-12-01)
- **245 exercises, 980 questions** in `lot01.json` to `lot26.json` (plus the two sample files). Before the 2026-12-01 pass the bank had 229 exercises and 916 questions (an earlier version of this recap said 231 and 924, which was wrong). Four texts in the older lots are 125 to 134 words long (never under 120); all new texts are 135 words or more. Lots 18 to 21 are the first vocabulary length-bias round and lots 22 to 25 the second (see below).
- Earlier state: 165 exercises, 660 questions in `lot01.json` to `lot17.json`. The 125 exercises of the previous bank (500 questions, 436 in the numbered lots plus 64 in the old legacy lot) were all rewritten, and 40 new exercises (`p6-601` to `p6-648`) were added. Ids of rewritten exercises are unchanged.
- Texts: 135 to 190 words (average 147), several paragraphs, figures, dates and names to cross-check. Nothing under 120 words.
- Explanations: every explanation quotes the word or sentence that decides the answer. None mentions the position of a choice, because choices are shuffled at draw time.
- Answer positions are exactly balanced: 25% each at A, B, C and D.
- Every exercise has at least one sentence insertion (about 1.1 per text on average). Insertion choices stay within 25% of each other in length and the answer is never the only longest or only shortest one. Word and phrase choices differ by at most one word in length.
- All 660 answers were solved blind (no key) by separate reviewers. 659 matched the key. Weak alternatives they pointed out were fixed in the 13 most doubtful blanks.

## Level correction pass (2026-12-01)
A Haiku evaluation (`eval-part6/verdict-2026-12-01.md`) found the mechanics clean but the level too high: C1 about 25 to 30%, A2/B1 about 10%, plus one strong and six moderate double keys and 30 vocabulary answers tied for shortest.
- **Double keys**: p6-431#4 (Upon/Pending), 273#4, 309#4, 413#2, 471#4, 504#4 and 724#3 got new distractors. Weak cases p6-203#2 and p6-451#2 had one distractor made clearly wrong. Ids and answer positions are unchanged.
- **Vocabulary ties**: the 30 vocabulary answers tied for the shortest choice were fixed by replacing distractors. Eleven look-alike sets (consign/convene/confront, restrain/restrict/resolve, compiled/comprised/composed, moderate/mandate/mediate...) were replaced at the same time. Vocabulary answers tied for the shortest or the longest choice: 0 (a second Haiku evaluation found 20 longest-choice ties, now fixed). Strictly shortest: 27 of 278 (10%). p6-636#2 (by/until) and p6-443#3 (If/While) got new distractors.
- **Level**: about 75 blanks with C1 words or connectors (`inasmuch as`, `irrespective of whether`, `commensurate`, `countersign`, `accrue`, `substantiated`, `acquaint`, `contend`, `failing which`, `In the event that` ...) were rewritten with common business words (`sign`, `carry`, `supported`, `provide`, `argue`, `otherwise`, `since`, `depend on`...). Answer positions were kept, explanations rewritten.
- **New A2/B1 texts**: 16 exercises `p6-731` to `p6-746` (`lot26.json`), 64 questions, plain office topics (parking, welcome letter, library, hotel booking, gym, recycling, job ad, meeting change, bakery, software update, delivery delay, bike rental, supplies, training day, restaurant review, open day). Each has one sentence insertion (length ratio at most 1.15, never strictly the longest or shortest answer by design), 135 to 150 words. Answer positions are exactly balanced over the bank: 245 each.
- Blind solve of the 89 exercises touched by the pass (every blank, no key) is reported in the pull request.
- **Level estimate (reading estimate, not a measured count)**: A2/B1 about 20%, B2 about 60%, C1 about 18 to 20%. An independent Haiku re-evaluation of the same ids is the next step.
- Not changed: the explanations that say "former/latter" (p6-470, 471, 493, 494) (they point to the text, not to a choice position).

## Vocabulary length bias (audit of 2026-11-28)
- The audit found the correct answer was the shortest choice in 54% of 136 vocabulary questions (77 of 136 counting ties).
- 40 existing vocabulary blanks had their distractors replaced so that the answer is no longer the shortest choice. The correct word and its position are unchanged.
- 32 new exercises (`p6-651` to `p6-688`, ids ending in 1 to 8 per batch of ten) add 63 vocabulary blanks whose answer is middle-length or longest, never the shortest.
- Result on 199 vocabulary blanks: answer shortest or tied-shortest in 19%, strictly longest in 26%, middle in 36%, tied-longest in 20%.
- Rule for new vocabulary blanks: the answer is never the shortest or tied-shortest choice and never more than twice the shortest length. Use `check.py --vocab`-style checks (or equivalent) before submitting.
- All new and edited exercises were solved blind by separate reviewers: every key matched, and the few ambiguous blanks (p6-651, p6-668, p6-684, p6-466) were fixed.

## Second audit round (2026-11-29)
- The first fix overshot: the correct vocabulary answer was now the longest (or tied-longest) in 47% of cases and the shortest in 17%. The 42 questions where the answer tied for the longest choice got new distractors, so it is now longest-or-tied in 26% and shortest-or-tied in 19% over 263 vocabulary blanks.
- Eight insertion blanks were slightly outside +-20% in length (p6-263, 402, 435, 450, 488, 656, 678, 687). Every insertion blank now has longest/shortest of at most 1.12 to 1.2, and 22 borderline ones were tightened to 1.12 or less.
- p6-626, p6-627 and p6-655 (186-187 words) were trimmed to 165-168 words. Two stray double punctuation marks were fixed.
- Chat and text-message formats belong to Part 7 in the real TOEIC. The six `text_message` and `online_chat` exercises (p6-309, 441, 480, 481, 614, 618) became emails, memos or notices. Part 6 must not use these two document types.
- 32 new exercises (`p6-691` to `p6-728`) in `lot22` to `lot25`, with two vocabulary blanks each: answers strictly shortest, strictly longest or in the middle, never tied for an extreme. Formats: email, letter, memo, notice, article, web page, advertisement, review, job ad, form.
- New and modified exercises were solved blind: every key matched. The few blanks reviewers found arguable (p6-495, 441, 674, 692, 703, 704, 721) were fixed.

## Problems found in the previous corpus (all fixed)
- 32+ explanations referred to "the first option" or "first sentence", which is wrong after shuffling.
- 86 texts were under 120 words, with an average of 113.
- Many insertions had off-topic or silly distractors, or the correct sentence was the only longest or shortest.
- B1-level connectors (because, but, so) and spelling-trap distractors (offend/offer/offload).
- The old count of 500 mixed the legacy lot (64 questions) with 436 in the numbered lots.

## Rules for new questions
1. **Insertions**: the three wrong sentences are as long, as formal and as related to the topic as the correct one. Each reuses a keyword or idea from the text but fails logically (contrast, cause, sequence, pronoun reference, verb tense, a figure or date elsewhere in the text). The sentence that follows the blank should hold a cue ("this requirement", "By contrast") that only one candidate satisfies.
2. Exactly one sentence fits, and the correct one is never unique by length or tone.
3. **Words and grammar**: all four options are grammatically possible at first sight and only one is correct. Test verb forms, fixed prepositions, collocations and connectors (however, nevertheless, given that, provided that). Word options differ by at most one word.
4. Only one defensible answer per blank: no two synonyms that both fit.
5. Text of 135 to 190 words, with at least one piece of information to cross-check between paragraphs.
6. Four blanks per text, spread across grammar, vocabulary, connector and insertion.
7. Explanation in English, with no mention of the position of a choice.
8. `dart run tool/validate_questions.dart` must stay green.

## Next free ids
New exercises continue at `p6-747` and `lot27.json` (ids `p6-2xx` to `p6-5xx`, `p6-601` to `p6-728`, `p6-731` to `p6-746` are used).
