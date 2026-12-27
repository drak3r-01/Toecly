import type { SelectableSkin } from './skins.ts';

/** The colour picked by the visitor. Every chameleon of the page without a reason to wear another one follows it. */
export const chosenSkin = $state<{ name: SelectableSkin }>({ name: 'green' });
