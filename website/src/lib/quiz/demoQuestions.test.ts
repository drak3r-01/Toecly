import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { test } from 'node:test';
import { demoQuestions, type DemoQuestion } from './demoQuestions.ts';

test('the questions of the site are still those of the app', () => {
	const folder = new URL('../../../../assets/questions/part5/', import.meta.url);
	const bank = readdirSync(folder)
		.filter((name) => name.endsWith('.json'))
		.flatMap((name) => JSON.parse(readFileSync(new URL(name, folder), 'utf8')) as DemoQuestion[]);
	for (const question of demoQuestions) {
		const original = bank.find(({ id }) => id === question.id);
		assert.ok(original, `${question.id} is no longer in the app`);
		const { sentence, choices, answerIndex, explanation } = original;
		assert.deepEqual(question, { id: question.id, sentence, choices, answerIndex, explanation });
	}
});
