// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';
import starlightSocialIcons from './src/plugins/socialIcons';

const SITE = "https://cobblenav.mealam.dev";

// https://astro.build/config
export default defineConfig({
	site: SITE,
	trailingSlash: "always",

	integrations: [
		starlightSocialIcons({
			// maven: "",
			modrinth: "https://modrinth.com/mod/cobblemon-pokenav",
			curseforge: "https://www.curseforge.com/minecraft/mc-mods/cobblemon-pokenav",
		}),

		starlight({
			title: 'CobbleNav Docs',
			description: 'Official wiki for CobbleNav, the Cobblemon PokéNav mod. Check which Pokémon spawn near you, their spawn chances and conditions, and find them with the PokéFinder radar.',
			lastUpdated: true,
			head: [
				{ tag: 'meta', attrs: { name: 'keywords', content: 'CobbleNav, Cobblemon, PokéNav, Pokenav, PokéFinder, FishingNav, Cobblemon spawns, spawn checker, Minecraft mod, Fabric, NeoForge, wiki' } },
				{ tag: 'meta', attrs: { name: 'theme-color', content: '#3f7e65' } },
				{ tag: 'meta', attrs: { property: 'og:image', content: `${SITE}/og-image.png` } },
				{ tag: 'meta', attrs: { property: 'og:image:alt', content: 'CobbleNav logo' } },
				{ tag: 'meta', attrs: { name: 'twitter:card', content: 'summary' } },
				{ tag: 'meta', attrs: { name: 'twitter:image', content: `${SITE}/og-image.png` } },
				{
					tag: 'script',
					attrs: { type: 'application/ld+json' },
					content: JSON.stringify({
						'@context': 'https://schema.org',
						'@type': 'WebSite',
						name: 'CobbleNav Wiki',
						alternateName: ['CobbleNav Docs', 'Cobblemon PokéNav Wiki'],
						url: `${SITE}/`,
						about: {
							'@type': 'SoftwareApplication',
							name: 'CobbleNav',
							applicationCategory: 'GameApplication',
							operatingSystem: 'Minecraft 1.21.1 (Fabric, NeoForge)',
							url: 'https://modrinth.com/mod/cobblemon-pokenav',
							sameAs: [
								'https://modrinth.com/mod/cobblemon-pokenav',
								'https://www.curseforge.com/minecraft/mc-mods/cobblemon-pokenav',
								'https://github.com/MeAlam1/cobblenav',
							],
						},
					}),
				},
			],
			logo: {
				src: './src/assets/icon.png',
				alt: 'CobbleNav Logo',
			},

			social: [
				{ icon: 'github', label: 'GitHub', href: 'https://github.com/MeAlam1/cobblenav' },
				// { icon: 'discord', label: 'Discord', href: '' },
			],

			components: {
				ContentPanel: "./src/components/starlight/ContentPanel.astro",
				SocialIcons: "./src/components/starlight/SocialIcons.astro",
				Footer: "./src/components/starlight/Footer.astro",
			},
			
			customCss: ["./src/styles/starlight.css"],

			sidebar: [
				{ 
					label: 'Getting Started',
					items: [
						{ label: 'Introduction', slug: 'getting-started' },
						{ label: 'Configuration', slug: 'configuration' },
						{ label: 'Commands', slug: 'commands' },
						{ label: 'Spawn Catalogue', slug: 'spawn-catalogue' },
					]
				},
				{
					label: 'Items',
					items: [{ autogenerate: { directory: 'item' } }]
				},
				{
					label: "Addon Development",
					items: [{ autogenerate: { directory: 'addons' } }]
				}
			],
		}),
	],
});
