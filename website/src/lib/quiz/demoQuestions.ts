/** A few questions of the app, copied from assets/questions/part5 (demoQuestions.test.ts checks that they stay the same). */
export interface DemoQuestion {
	id: string;
	/** The blank is written ___. */
	sentence: string;
	choices: string[];
	answerIndex: number;
	explanation: string;
}

export const demoQuestions: DemoQuestion[] = [
	{
		id: 'p5-2964',
		sentence: 'The meeting is ___ for Wednesday at 2 p.m.',
		choices: ['scattered', 'scratched', 'scanned', 'scheduled'],
		answerIndex: 3,
		explanation: "'Scheduled for' means planned for a time."
	},
	{
		id: 'p5-2817',
		sentence: 'The package will be delivered ___ five working days.',
		choices: ['between', 'among', 'within', 'upon'],
		answerIndex: 2,
		explanation: "'Within' means not later than the end of a period."
	},
	{
		id: 'p5-2873',
		sentence: 'The company will ___ a prize to the best salesperson.',
		choices: ['aware', 'afford', 'award', 'avoid'],
		answerIndex: 2,
		explanation: "To 'award' a prize is to give it."
	},
	{
		id: 'p5-2795',
		sentence: 'The workers stopped ___ when the alarm rang.',
		choices: ['to work', 'working', 'worked', 'work'],
		answerIndex: 1,
		explanation: "'Stop + -ing' means to end an activity. 'To work' would mean stopping in order to work."
	},
	{
		id: 'p5-2834',
		sentence: 'Both candidates are ___ qualified for the job.',
		choices: ['well', 'good', 'better', 'best'],
		answerIndex: 0,
		explanation: "'Well qualified' uses the adverb 'well' with the participle."
	}
];
