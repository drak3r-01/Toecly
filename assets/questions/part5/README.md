# Part 5: Incomplete Sentences

A lot is a JSON list. **One exercise = one sentence with one blank = one question.**

```json
[
  {
    "id": "p5-001",
    "sentence": "The meeting has been ___ until next Monday.",
    "choices": ["postpone", "postponed", "postponing", "postpones"],
    "answerIndex": 1,
    "category": "grammar",
    "explanation": "Passive voice: 'has been' + past participle."
  }
]
```

| Field | Required | Rule |
|---|---|---|
| `id` | yes | Unique across all lots, never changed. |
| `sentence` | yes | Must contain the blank marker `___` (three underscores). |
| `choices` | yes | Exactly 4 strings. |
| `answerIndex` | yes | 0 to 3. |
| `explanation` | yes | In English. |
| `category` | no | `grammar` or `vocabulary`. |

Official style: test grammar (tenses, prepositions, connectors, word forms) and
business vocabulary. Common test types: word form, preposition, conjunction, pronoun,
verb tense, meaning of a word.

Shared rules: [docs/QUESTION_FORMAT.md](../../../docs/QUESTION_FORMAT.md). Writing and correction rules for all parts: [docs/question-writing-guide.md](../../../docs/question-writing-guide.md).
Validate with `dart run tool/validate_questions.dart`.

## Generation guidelines (realistic TOEIC level)

Target: the **real TOEIC level**, a mix of A2 to C1 with mostly **B1 and B2**. Roughly 25% easy (A2/B1), 55% medium (B2), at most 20% harder (C1). Candidates must never feel the question is a trick or a vocabulary quiz.

**What to test**: everyday workplace grammar (tenses, prepositions, word forms, conjunctions, pronouns, relative clauses, comparatives, passive, gerund/infinitive) and common business vocabulary (office, travel, meetings, purchasing, recruitment, customer service, marketing). Avoid niche idioms, legal or financial jargon and sentence structures that need a second reading (inversion, stacked clauses, formal subjunctive).

**Choices**:
1. Four choices, exactly one correct, and no other choice defensible in the sentence. Re-read each item looking for a second choice that works.
2. The three wrong choices are grammatically possible in some other sentence but fail here. No obviously ungrammatical distractor.
3. All four choices share the same part of speech.
4. **No length bias**: choice lengths look natural and vary. Never pad or trim choices to make them equal, and never engineer ties to hide the answer. Across the bank the correct answer should be strictly the longest in at most about a quarter of items and strictly the shortest in at most about a quarter, so at least half sit in between.
5. **Balanced position**: across a lot, the correct answer falls about 25% on each of A, B, C, D.
6. **Plausible distractors**: wrong choices are real words of the same field of meaning that fail through collocation, preposition or exact meaning. No look-alike spellings (temper/tender/tamper/taper), no shared-prefix sets, no nonsense words.
7. **Common vocabulary**: answers are words a professional meets often (office, travel, meetings, purchasing, recruitment, customer service, marketing). No Latin or legal jargon and no rare words. Keep contracts, insurance, law and finance to a small share of the bank.
8. **Grammar / vocabulary mix**: keep the bank close to 50% grammar and 50% vocabulary, as on the real test.

**Sentence**: 6 to 18 words, short and natural, realistic workplace context, one blank `___`.

**Explanation** (English): state the rule or meaning tested and why each of the three other choices fails.

**Category**: `grammar` or `vocabulary`, exact label.

**Before submitting a lot**: `dart run tool/validate_questions.dart` must pass. Check the bias points above.

Reference recap: [docs/question-recaps/part5.md](../../../docs/question-recaps/part5.md).
