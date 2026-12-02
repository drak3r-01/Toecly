import { translations, type Language, type Translation } from './translations.ts';

const STORAGE_KEY = 'toecly-language';

class LanguageState {
	current = $state<Language>('fr');

	/** Texts of the current language. */
	get text(): Translation {
		return translations[this.current];
	}

	set(language: Language) {
		this.current = language;
		document.documentElement.lang = language;
		try {
			localStorage.setItem(STORAGE_KEY, language);
		} catch {
			// Storage can be blocked (private mode): the choice just won't be remembered.
		}
	}

	toggle() {
		this.set(this.current === 'fr' ? 'en' : 'fr');
	}

	/** Picks the saved language, else the browser's. The prerendered page is always French. */
	restore() {
		let saved: string | null = null;
		try {
			saved = localStorage.getItem(STORAGE_KEY);
		} catch {
			// See set().
		}
		if (saved === 'fr' || saved === 'en') {
			this.set(saved);
		} else if (!navigator.language.startsWith('fr')) {
			this.set('en');
		}
	}
}

export const language = new LanguageState();
