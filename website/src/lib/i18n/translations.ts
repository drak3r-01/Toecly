import type { SelectableSkin } from '#lib/chameleon/skins.ts';

export type Language = 'fr' | 'en';

interface Scene {
	title: string;
	text: string;
	alt: string;
}

interface DownloadTexts {
	label: string;
	hint: string;
	steps: string[];
}

/** In titles, the words between stars stand on a leaf. */
export interface Translation {
	meta: { title: string; description: string };
	header: Record<
		'home' | 'menu' | 'language' | 'download' | 'try' | 'app' | 'questions' | 'colors' | 'windows',
		string
	>;
	hero: Record<'title' | 'subtitle' | 'download' | 'try' | 'windowAlt' | 'phoneAlt', string>;
	quiz: Record<
		| 'title'
		| 'subtitle'
		| 'label'
		| 'blank'
		| 'keys'
		| 'right'
		/** {answer} is replaced by the right word. */
		| 'wrong'
		| 'rightAnswer'
		| 'wrongAnswer'
		| 'next'
		| 'finish'
		| 'outOf'
		| 'perfect'
		| 'good'
		| 'keepGoing'
		| 'getApp'
		| 'restart',
		string
	>;
	tour: Record<'catch' | 'reading-right' | 'exam-sheet' | 'words' | 'celebration', Scene>;
	questions: {
		title: string;
		subtitle: string;
		part: string;
		parts: [string, string, string];
		extras: { title: string; text: string }[];
		private: { title: string; text: string };
	};
	colors: { title: string; subtitle: string; legend: string; alt: string; names: Record<SelectableSkin, string> };
	windows: {
		title: string;
		subtitle: string;
		keys: { keys: string[]; action: string }[];
		homeAlt: string;
		readingAlt: string;
	};
	download: {
		title: string;
		subtitle: string;
		android: DownloadTexts;
		windows: DownloadTexts;
		latestVersion: string;
		allReleases: string;
		loading: string;
		unavailable: string;
	};
	footer: Record<'trademark' | 'source' | 'releases' | 'report', string>;
	notFound: { title: string; home: string };
}

export const translations: Record<Language, Translation> = {
	fr: {
		meta: {
			title: 'Toecly : attrape le TOEIC',
			description:
				'Plus de 2 200 questions de TOEIC Reading, des examens blancs et un caméléon. Gratuit, sans compte et sans connexion, sur Android et Windows.'
		},
		header: {
			home: 'Toecly, haut de la page',
			menu: 'Sections de la page',
			language: 'Langue',
			download: 'Télécharger',
			try: 'Essayer',
			app: 'L’app',
			questions: 'Questions',
			colors: 'Couleurs',
			windows: 'Sur PC'
		},
		hero: {
			title: '*Attrape* le TOEIC',
			subtitle:
				'Plus de 2 200 questions Reading pour t’entraîner sur ton téléphone ou ton PC. Gratuit, sans compte et sans connexion.',
			download: 'Télécharger',
			try: 'Essayer ici',
			windowAlt: 'L’accueil de Toecly sur Windows : score estimé, objectif du jour et résultats par partie.',
			phoneAlt: 'L’accueil de Toecly sur un téléphone, avec un score Reading estimé à 460 sur 495.'
		},
		quiz: {
			title: 'À toi. Attrape *la bonne.*',
			subtitle: 'Cinq vraies questions de la Partie 5, corrigées tout de suite. Le caméléon s’occupe du reste.',
			label: 'Essai de cinq questions',
			blank: 'mot manquant',
			keys: 'Au clavier : A, B, C ou D pour répondre',
			right: 'Bien attrapé !',
			wrong: 'Raté, c’était « {answer} »',
			rightAnswer: 'Bonne réponse',
			wrongAnswer: 'Mauvaise réponse',
			next: 'Suivant',
			finish: 'Terminer',
			outOf: 'sur',
			perfect: 'Rien ne t’échappe. Il en reste 2 223 dans l’app.',
			good: 'Belle prise. Il en reste 2 223 dans l’app.',
			keepGoing: 'Ça s’apprivoise. L’app garde tes erreurs pour que tu les retravailles.',
			getApp: 'Télécharger',
			restart: 'Rejouer'
		},
		tour: {
			catch: {
				title: 'La bonne réponse ? *Attrapée.*',
				text: 'Tu touches, il tire la langue. La correction et son explication arrivent aussitôt.',
				alt: 'Une question de la Partie 5 corrigée : le caméléon attrape la bonne réponse avec sa langue.'
			},
			'reading-right': {
				title: 'De vrais textes *à lire*',
				text: 'E-mails, annonces, articles, conversations : les Parties 6 et 7 comme dans le vrai test.',
				alt: 'Un e-mail de réservation d’hôtel et la question qui l’accompagne, corrigée.'
			},
			'exam-sheet': {
				title: 'Le vrai format, *sans le stress*',
				text: '100 questions, 75 minutes, la correction à la fin et une estimation de ton score.',
				alt: 'La feuille de réponses de l’examen blanc : chaque question est une feuille, verte une fois répondue.'
			},
			words: {
				title: '469 mots *à apprivoiser*',
				text: 'Des cartes à faire glisser : à droite quand tu sais, à gauche pour les revoir.',
				alt: 'Une carte de vocabulaire avec le mot et une phrase d’exemple.'
			},
			celebration: {
				title: 'Et on fête *chaque séance*',
				text: 'Un objectif par jour, une série à tenir et huit succès à débloquer.',
				alt: 'La fin d’une session réussie : le caméléon danse sous une pluie de feuilles.'
			}
		},
		questions: {
			title: 'Trois parties, *2 228 questions*',
			subtitle: 'Du A2 au C1, avec une majorité de B1 et B2 comme dans le vrai test. Chaque réponse est expliquée.',
			part: 'Partie',
			parts: ['Phrases à compléter', 'Textes à compléter', 'Compréhension de textes'],
			extras: [
				{ title: 'Tes erreurs reviennent', text: 'Les questions ratées sont gardées, jusqu’à 500, pour les retravailler.' },
				{ title: 'Tes points faibles', text: 'Un entraînement ciblé sur les catégories qui te résistent.' },
				{ title: 'Ton score estimé', text: 'Sur 495 en Reading, et une idée du total sur 990.' },
				{ title: 'Ta série de jours', text: 'Ton objectif quotidien, avec un rappel si tu veux sur Android.' },
				{ title: 'Pause quand tu veux', text: 'Une session interrompue reprend là où tu t’es arrêté.' },
				{ title: 'Jamais le même ordre', text: 'Les réponses changent de place : impossible de retenir « la B ».' },
				{ title: 'Huit succès', text: 'Pour tes séries, tes bonnes réponses et tes mots appris.' },
				{ title: 'À ton goût', text: 'Clair ou sombre, taille du texte, sons, français ou anglais.' }
			],
			private: {
				title: 'Zéro compte. Zéro pub. *Zéro connexion.*',
				text: 'Les questions sont dans l’app et ta progression reste sur ton appareil. Dans le métro ou dans l’avion, rien ne change.'
			}
		},
		colors: {
			title: 'Choisis *sa couleur*',
			subtitle: 'Six caméléons t’attendent dans les réglages. Essaie : il change aussi sur cette page.',
			legend: 'Couleur du caméléon',
			alt: 'L’accueil de l’app avec le caméléon de la couleur choisie.',
			names: { green: 'Vert', sun: 'Jaune', pink: 'Rose', wine: 'Bordeaux', violet: 'Violet', blue: 'Bleu' }
		},
		windows: {
			title: 'Et sur ton PC, *il est chez lui*',
			subtitle: 'La même app, taillée pour un grand écran : le texte à gauche, la question à droite, et tout au clavier.',
			keys: [
				{ keys: ['A', 'B', 'C', 'D'], action: 'Répondre' },
				{ keys: ['Entrée'], action: 'Continuer' },
				{ keys: ['F'], action: 'Marquer' }
			],
			homeAlt: 'L’accueil de Toecly dans une fenêtre Windows, avec la barre de navigation à gauche.',
			readingAlt: 'Un texte de la Partie 7 à gauche et sa question corrigée à droite.'
		},
		download: {
			title: 'Prêt à *l’attraper ?*',
			subtitle: 'Toecly est gratuit et son code est public. Prends la dernière version ici.',
			android: {
				label: 'Android',
				hint: 'Android 8 ou plus récent',
				steps: [
					'Ouvre le fichier .apk une fois téléchargé.',
					'Autorise ton navigateur à installer des applications si Android te le demande.'
				]
			},
			windows: {
				label: 'Windows',
				hint: 'Windows 10 ou 11',
				steps: ['Décompresse tout le dossier .zip : il n’y a rien à installer.', 'Lance toecly.exe, sans le séparer des autres fichiers.']
			},
			latestVersion: 'Dernière version :',
			allReleases: 'Voir toutes les versions',
			loading: 'Recherche de la dernière version…',
			unavailable: 'Voir les versions sur GitHub'
		},
		footer: {
			trademark: '« TOEIC » est une marque déposée d’ETS, qui n’est pas affiliée à Toecly. Les questions sont originales.',
			source: 'Code source',
			releases: 'Versions',
			report: 'Signaler un problème'
		},
		notFound: { title: 'Raté, cette page *n’existe pas*', home: 'Retour au site' }
	},
	en: {
		meta: {
			title: 'Toecly: catch the TOEIC',
			description:
				'Over 2,200 TOEIC Reading questions, mock exams and a chameleon. Free, no account, no connection, on Android and Windows.'
		},
		header: {
			home: 'Toecly, top of the page',
			menu: 'Sections of the page',
			language: 'Language',
			download: 'Download',
			try: 'Try it',
			app: 'The app',
			questions: 'Questions',
			colors: 'Colours',
			windows: 'On PC'
		},
		hero: {
			title: '*Catch* the TOEIC',
			subtitle: 'Over 2,200 Reading questions to practise on your phone or your PC. Free, no account, no connection.',
			download: 'Download',
			try: 'Try it here',
			windowAlt: 'The home screen of Toecly on Windows: estimated score, daily goal and results for each part.',
			phoneAlt: 'The home screen of Toecly on a phone, with an estimated Reading score of 460 out of 495.'
		},
		quiz: {
			title: 'Your turn. Catch *the right one.*',
			subtitle: 'Five real Part 5 questions, corrected at once. The chameleon does the rest.',
			label: 'Five questions to try',
			blank: 'missing word',
			keys: 'On a keyboard: A, B, C or D to answer',
			right: 'Nice catch!',
			wrong: 'Missed, it was “{answer}”',
			rightAnswer: 'Right answer',
			wrongAnswer: 'Wrong answer',
			next: 'Next',
			finish: 'Finish',
			outOf: 'out of',
			perfect: 'Nothing gets past you. There are 2,223 more in the app.',
			good: 'Nice catch. There are 2,223 more in the app.',
			keepGoing: 'You will tame them. The app keeps your mistakes so you can work on them.',
			getApp: 'Download',
			restart: 'Play again'
		},
		tour: {
			catch: {
				title: 'Right answer? *Caught.*',
				text: 'You tap, out comes the tongue. The correction and its explanation follow at once.',
				alt: 'A corrected Part 5 question: the chameleon catches the right answer with its tongue.'
			},
			'reading-right': {
				title: 'Real texts *to read*',
				text: 'E-mails, notices, articles, chats: Parts 6 and 7 as in the real test.',
				alt: 'A hotel booking e-mail and its question, corrected.'
			},
			'exam-sheet': {
				title: 'The real format, *without the stress*',
				text: '100 questions, 75 minutes, corrections at the end and an estimate of your score.',
				alt: 'The answer sheet of the mock exam: each question is a leaf, green once answered.'
			},
			words: {
				title: '469 words *to tame*',
				text: 'Cards to swipe: right when you know, left to see them again.',
				alt: 'A vocabulary card with the word and an example sentence.'
			},
			celebration: {
				title: 'And we celebrate *every session*',
				text: 'A daily goal, a streak to keep and eight achievements to unlock.',
				alt: 'The end of a successful session: the chameleon dances under falling leaves.'
			}
		},
		questions: {
			title: 'Three parts, *2,228 questions*',
			subtitle: 'From A2 to C1, mostly B1 and B2 as in the real test. Every answer is explained.',
			part: 'Part',
			parts: ['Incomplete sentences', 'Text completion', 'Reading comprehension'],
			extras: [
				{ title: 'Mistakes come back', text: 'Missed questions are kept, up to 500, so you can work on them.' },
				{ title: 'Your weak points', text: 'Practice aimed at the categories that resist you.' },
				{ title: 'Your estimated score', text: 'Out of 495 in Reading, and an idea of the total out of 990.' },
				{ title: 'Your streak', text: 'Your daily goal, with a reminder on Android if you want one.' },
				{ title: 'Stop any time', text: 'An interrupted session resumes where you left it.' },
				{ title: 'Never the same order', text: 'Answers change places: no way to memorise “it was B”.' },
				{ title: 'Eight achievements', text: 'For your streaks, your right answers and the words you learn.' },
				{ title: 'Your way', text: 'Light or dark, text size, sounds, French or English.' }
			],
			private: {
				title: 'No account. No ads. *No connection.*',
				text: 'The questions are in the app and your progress stays on your device. On the metro or on a plane, nothing changes.'
			}
		},
		colors: {
			title: 'Pick *its colour*',
			subtitle: 'Six chameleons are waiting in the settings. Try them: it changes on this page too.',
			legend: 'Colour of the chameleon',
			alt: 'The home screen of the app with the chameleon in the chosen colour.',
			names: { green: 'Green', sun: 'Yellow', pink: 'Pink', wine: 'Burgundy', violet: 'Violet', blue: 'Blue' }
		},
		windows: {
			title: 'On your PC, *it feels at home*',
			subtitle: 'The same app, tailored for a large screen: the text on the left, the question on the right, all from the keyboard.',
			keys: [
				{ keys: ['A', 'B', 'C', 'D'], action: 'Answer' },
				{ keys: ['Enter'], action: 'Continue' },
				{ keys: ['F'], action: 'Flag' }
			],
			homeAlt: 'The home screen of Toecly in a Windows window, with the navigation bar on the left.',
			readingAlt: 'A Part 7 text on the left and its corrected question on the right.'
		},
		download: {
			title: 'Ready to *catch it?*',
			subtitle: 'Toecly is free and its code is public. Get the latest version here.',
			android: {
				label: 'Android',
				hint: 'Android 8 or later',
				steps: [
					'Open the .apk file once it is downloaded.',
					'Allow your browser to install apps if Android asks you to.'
				]
			},
			windows: {
				label: 'Windows',
				hint: 'Windows 10 or 11',
				steps: ['Extract the whole .zip folder: there is nothing to install.', 'Run toecly.exe, without taking it away from the other files.']
			},
			latestVersion: 'Latest version:',
			allReleases: 'See all versions',
			loading: 'Looking for the latest version…',
			unavailable: 'See the versions on GitHub'
		},
		footer: {
			trademark: '“TOEIC” is a registered trademark of ETS, which is not affiliated with Toecly. The questions are original.',
			source: 'Source code',
			releases: 'Versions',
			report: 'Report a problem'
		},
		notFound: { title: 'Missed, this page *does not exist*', home: 'Back to the site' }
	}
};
