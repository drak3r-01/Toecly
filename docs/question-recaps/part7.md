# Recap: corrections and level for Part 7 (Reading Comprehension)

## Target level
- Realistic TOEIC mix, A2 to C1 (mostly B1/B2). Calculations stay simple: one operation at most. No questions answered by a single keyword. On 2026-12-01, 19 heavy-arithmetic questions were replaced by lookup questions.
- Texts must be longer and denser than before: single document about 150 to 250 words, multiple documents about 300 to 400 words in total.

## Problems in the previous corpus
- **Longest answer too often correct**: on detail questions it was the only longest choice in 41% of cases; on main idea in 84%, and on purpose in 70%. A candidate can guess without reading the text.
- Detail questions too literal: the answer is often a copy of a sentence in the text. The real TOEIC paraphrases.
- Texts too short (about 115 words for single documents, about 210 words for multiple documents).
- Weak distractors, often unrelated to the document.

## Rules for new questions
1. **Paraphrase required**: the correct answer rewrites the text (synonyms, different structure). Distractors may reuse exact words from the text, but with a false meaning (misreading, wrong person, wrong date, unmet condition).
2. **Length**: the four choices have the same length within ±20%. The correct answer is never the only longest. Do not write a "complete" answer as a trap.
3. **Vary the types**: main idea, detail, inference, purpose, vocabulary in context, NOT-true, sentence insertion. No more than 40% detail questions in a lot.
4. **Inference**: the answer must follow from the text, not from outside knowledge. Check that no other answer also fits.
5. **Multiple documents**: the five questions must require cross-referencing at least two documents (e.g. the date in a notice and the conditions in an e-mail, an expert's name and the subject of an article). At least one question per exercise must require all three documents.
6. **Only one defensible answer** per question. Re-read the text looking for a second plausible choice.
7. Explanation in English: quote the sentence (or documents) that justifies the answer and say why the others fail.
8. Calculations: give all amounts in the text, and check each result.

## What to remove or rewrite
- Detail questions whose correct answer is clearly the longest.
- Single-document texts under 150 words and multiple-document sets under 300 words.
- Questions whose answer is a word-for-word copy of a sentence in the text.
- The validation (`dart run tool/validate_questions.dart`) must stay green.

## Multi-document pass (lots 37 to 43)
- Audit: only 4 of 124 sets had several documents, although the mock exam draws 5 multi-document sets (2 with two documents, 3 with three). Not-true (17), vocabulary-in-context (6) and sentence-insertion (2) questions were also rare.
- Added 36 multi-document sets (lots 37 to 42, ids p7-371 to p7-406): 18 with two documents and 18 with three. Each has exactly 5 questions, 300 to 400 words in total, at least one inference question, at most 2 detail questions, and cross-references between documents (calculations over several documents, conditions in one document applied to a case in another, time zones, discounts, deadlines).
- Added 6 single-document sets (lot 43, ids p7-407 to p7-412) with 4 sentence-insertion questions, plus not-true and vocabulary items.
- The bank now holds 166 sets (40 multi-document) and 702 questions.
- Checked: no explanation refers to the position of a choice (choices are shuffled at draw time); the correct answer is the only longest choice in about 9% of the new questions; answer positions are balanced.
- Next: keep adding multi-document sets with different document combinations, and have each new set solved blind by a second reader before merging.

## Rare-category pass (lots 44 and 45)
- Goal: strengthen the rarest categories after the multi-document pass: sentence insertion (6), vocabulary in context (38) and not-true (46).
- Added 14 sets (ids p7-413 to p7-426): 8 single-document sets (lot 44) and 6 multi-document sets (lot 45, 3 with two documents and 3 with three). Every set has one insertion question, one vocabulary question and one not-true question.
- The bank now has 180 sets, 764 questions: 20 insertion, 52 vocabulary and 60 not-true.
- Insertion rule that worked: the inserted sentence must contain an anchor that only one position satisfies (a pronoun or "those/that" pointing to the previous sentence, a number that is introduced just before, or a contrast). In a blind solve, sentences with a loose anchor ("That figure", "any other documents", "per session") were placed wrongly and were rewritten.
- Blind solve: every question was answered by a second reader that saw only the documents and the choices. Four insertion questions differed and were rewritten and re-solved.

## Level pass (2026-12-01, lots 19 to 46)
Correction pass after an independent evaluation of the bank (180 sets, 764 questions).
- **Insertion explanations**: the 18 sentence-insertion explanations named the marker letter, which is the answer. They now name the anchor sentence. The README says so.
- **Calculations**: p7-377#2, 379#2, 384#1, 396#3, 412#1, 421#4, 426#4 and 375#5 (a date count) now need a lookup or a single operation. Multi-step items 418#4 and 420#4 were replaced by inference questions (these two sets had none).
- **Double key** p7-384#1 (percentage and kilograms both right): rewritten to ask for the difference in kilograms.
- **Choice lengths**: 34 items with a choice at least 1.5 times longer than another, and 11 vocabulary items where the answer tied for shortest or longest, were fixed by changing the distractors only. No item now exceeds a ratio of 1.5, and no vocabulary answer ties an extreme.
- **Labels**: p7-254#2, 254#3 and 310#4 are `detail`, not `inference`.
- **Set size**: single-document sets went from 132 of 134 with 4 questions to 50 with 2, 48 with 3 and 36 with 4 (average 2.9), by dropping the weakest questions (rare categories and one inference per set are kept). Question ids are positional, so ids of kept questions after a dropped one shift down by one.
- **Mock exam**: it draws exercises, not questions. With the old bank (4 questions per single set) it drew about 111 questions. Now the average is 99.9 (range 92 to 109 over 20,000 simulated draws), which matches the real 100. It is not forced to exactly 100.
- **Position**: balanced per lot (A 155, B 156, C 150, D 157 over 618 questions). Insertion questions keep the marker order. Choices are shuffled at draw time anyway.
- **Level**: 12 dense single sets (lots 19 to 36, long sentences, many words of 9 letters or more) were removed, and 52 easy A2/B1 single sets were added: lot46 (12 sets, p7-427 to p7-438) and lot47 (40 sets, p7-439 to p7-478). The new sets use short sentences (about 8 words), everyday vocabulary, 120 to 170 words (forms, schedules and text messages a little shorter) and 2 or 3 questions each, with at least one inference question. They cover notices, e-mails, advertisements, memos, web pages, letters, reviews, forms, job ads, text messages and chats. A re-evaluation of the first version found only about 11% of the questions at A2/B1 by surface indicators (sentences of 15 words or fewer and at most 7% words of 9 letters or more); with lot47 the same indicators give 24.5%. These are surface indicators, not a CEFR measure; C1 is estimated at about 13% of the sets.
- **Chats and text messages** stay in Part 7 (17 sets plus 1 new): they exist in the real test. The guide now forbids them only in Part 6.
- **Bank**: 220 sets, 738 questions (46 multi-document sets with 5 questions each; 174 single sets, average 2.9 questions). Category mix: detail 32%, inference 37%, main idea 8%, purpose 9%, NOT true 7%, vocabulary 5%, insertion 3%.
- **Blind solve**: the 78 changed questions and the 31 questions of lot46 were answered by one reader, and the 120 questions of lot47 by another, each seeing only documents and choices. All answers matched the key. One item (p7-466#2, NOT required) had a second defensible choice and was rewritten. The unchanged questions were not re-solved.

## Full blind solve and broken items (2026-12-01, iteration 3)
- A second evaluation found five questions whose choices belonged to another set (p7-301#1, 304#1, 305#1, 308#1, 317#1). They were already in the bank before this pass (checked on main), not caused by dropping questions. Their prompt and choices were rewritten from the texts. p7-378#2 now asks which week is left out of the claim.
- No two questions share the same four choices any more. Remaining overlaps are plain numbers such as "20 euros".
- **The whole Part 7 bank (738 questions, 220 sets) was solved blind** by five readers who saw only the documents and the choices. 732 answers matched the key on the first pass. The six others were real defects, now fixed and re-solved: p7-254#3 (the reply gave two prices for a listener place), p7-295#3 and p7-329#4 (the prompt asked for what is true while the key was the false statement), p7-330#3 (the answer was not implied by the ad), p7-398#5 (the key left out "consecutive") and p7-416#2 (the false statement was only implied).
