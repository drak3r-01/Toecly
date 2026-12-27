/** Colours of the chameleon, the same as ChameleonSkin in the app. */
export const skins = {
	green: { body: '#1fc98b', shade: '#0b6b55', stripe: '#12a974', chip: '#d2f7e5', tongue: '#ff4f8b' },
	sun: { body: '#ffcb3d', shade: '#8a5a00', stripe: '#f2b00f', chip: '#fff1cc', tongue: '#ff4f8b' },
	pink: { body: '#ff6fa3', shade: '#96164c', stripe: '#ee4584', chip: '#ffdce8', tongue: '#c2185b' },
	wine: { body: '#b83a63', shade: '#4e0d24', stripe: '#99264d', chip: '#f5d9e2', tongue: '#ff4f8b' },
	violet: { body: '#9b7bff', shade: '#43229e', stripe: '#7f5af0', chip: '#e8e0ff', tongue: '#ff4f8b' },
	blue: { body: '#4db5ff', shade: '#0e4c86', stripe: '#2797e8', chip: '#d9efff', tongue: '#ff4f8b' },
	lime: { body: '#c9f24b', shade: '#5b7f0a', stripe: '#a5d32b', chip: '#f0fbd0', tongue: '#ff4f8b' },
	coral: { body: '#ff7a5c', shade: '#8e2a14', stripe: '#e85b3b', chip: '#ffe0d8', tongue: '#c2185b' }
} as const;

export type SkinName = keyof typeof skins;

/** Lime and coral are kept for right and wrong answers. */
export const selectableSkins = ['green', 'sun', 'pink', 'wine', 'violet', 'blue'] as const satisfies SkinName[];
export type SelectableSkin = (typeof selectableSkins)[number];

export function skinVariables(name: SkinName): string {
	const { body, shade, stripe, tongue } = skins[name];
	return `--body:${body};--shade:${shade};--stripe:${stripe};--tongue:${tongue}`;
}
