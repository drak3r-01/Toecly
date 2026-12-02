export type Language = 'fr' | 'en';

export interface Translation {
	nav: { features: string; screenshots: string; download: string };
	hero: { badge: string; title: string; highlight: string; subtitle: string; cta: string; more: string };
	features: {
		title: string;
		items: { title: string; text: string }[];
	};
	screenshots: { title: string; subtitle: string };
	download: {
		title: string;
		subtitle: string;
		android: string;
		androidHint: string;
		windows: string;
		windowsHint: string;
		latestVersion: string;
		allReleases: string;
		loading: string;
		unavailable: string;
	};
	footer: { tagline: string; source: string };
}

export const translations: Record<Language, Translation> = {
	fr: {
		nav: { features: 'Fonctionnalités', screenshots: 'Aperçu', download: 'Télécharger' },
		hero: {
			badge: '100 % hors ligne · Android et Windows',
			title: 'Prépare le TOEIC Reading,',
			highlight: 'où tu veux.',
			subtitle:
				'Plus de 2 000 questions des Parties 5, 6 et 7, des examens blancs au vrai format et une estimation de ton score. Sans compte, sans connexion.',
			cta: 'Télécharger',
			more: 'Découvrir'
		},
		features: {
			title: 'Tout ce qu’il faut pour progresser',
			items: [
				{
					title: 'Parties 5, 6 et 7',
					text: 'Phrases à compléter, textes à trous et lecture de documents : un vrai mélange de niveaux, du A2 au C1.'
				},
				{
					title: 'Examen blanc',
					text: '100 questions en 75 minutes, dans le format de l’examen. La correction arrive à la fin, comme le jour J.'
				},
				{
					title: 'Estimation du score',
					text: 'Une approximation de ton score Reading (sur 495) et du total sur 990, mise à jour au fil de tes séances.'
				},
				{
					title: 'Révision intelligente',
					text: 'Tes erreurs sont gardées de côté pour que tu les retravailles jusqu’à ce qu’elles soient acquises.'
				},
				{
					title: 'Cartes de vocabulaire',
					text: 'Des centaines de mots et expressions fréquents du TOEIC, à réviser en quelques minutes par jour.'
				},
				{
					title: 'Aucune donnée collectée',
					text: 'Pas de compte, pas de réseau : tout reste sur ton appareil. Tu peux t’entraîner dans le train ou en avion.'
				}
			]
		},
		screenshots: {
			title: 'Un design chaleureux',
			subtitle: 'Thème clair ou sombre, avec six couleurs d’accent au choix.'
		},
		download: {
			title: 'Télécharge Toecly',
			subtitle: 'Toujours la dernière version, directement depuis GitHub.',
			android: 'Télécharger pour Android',
			androidHint: 'Fichier .apk à installer sur ton téléphone',
			windows: 'Télécharger pour Windows',
			windowsHint: 'Archive .zip : décompresse-la puis lance toecly.exe',
			latestVersion: 'Dernière version',
			allReleases: 'Toutes les versions',
			loading: 'Recherche de la dernière version…',
			unavailable: 'Voir les versions sur GitHub'
		},
		footer: { tagline: 'Toecly, une app d’entraînement au TOEIC Reading.', source: 'Code source' }
	},
	en: {
		nav: { features: 'Features', screenshots: 'Preview', download: 'Download' },
		hero: {
			badge: '100% offline · Android and Windows',
			title: 'Prepare for TOEIC Reading,',
			highlight: 'anywhere.',
			subtitle:
				'Over 2,000 questions for Parts 5, 6 and 7, real-format mock exams and a score estimate. No account, no connection.',
			cta: 'Download',
			more: 'Discover'
		},
		features: {
			title: 'Everything you need to improve',
			items: [
				{
					title: 'Parts 5, 6 and 7',
					text: 'Sentence completion, text completion and document reading: a realistic mix of levels, from A2 to C1.'
				},
				{
					title: 'Mock exam',
					text: '100 questions in 75 minutes, in the real exam format. Corrections come at the end, like on test day.'
				},
				{
					title: 'Score estimate',
					text: 'An approximation of your Reading score (out of 495) and of the 990 total, updated as you practise.'
				},
				{
					title: 'Smart review',
					text: 'Your mistakes are kept aside so you can work on them until they stick.'
				},
				{
					title: 'Vocabulary cards',
					text: 'Hundreds of frequent TOEIC words and expressions, to review in a few minutes a day.'
				},
				{
					title: 'No data collected',
					text: 'No account, no network: everything stays on your device. Practise on the train or on a plane.'
				}
			]
		},
		screenshots: {
			title: 'A warm design',
			subtitle: 'Light or dark theme, with six accent colours to choose from.'
		},
		download: {
			title: 'Download Toecly',
			subtitle: 'Always the latest version, straight from GitHub.',
			android: 'Download for Android',
			androidHint: '.apk file to install on your phone',
			windows: 'Download for Windows',
			windowsHint: '.zip archive: extract it, then run toecly.exe',
			latestVersion: 'Latest version',
			allReleases: 'All versions',
			loading: 'Looking for the latest version…',
			unavailable: 'See releases on GitHub'
		},
		footer: { tagline: 'Toecly, a TOEIC Reading practice app.', source: 'Source code' }
	}
};
