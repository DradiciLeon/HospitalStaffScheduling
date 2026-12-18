/**
 * plugins/webfontloader.js
 *
 * Incarca fontul aplicatiei: Public Sans (foarte lizibil, gandit pentru interfete
 * institutionale; are si diacriticele romanesti ș, ț, ă, â, î).
 * webfontloader documentation: https://github.com/typekit/webfontloader
 */

export async function loadFonts () {
  const webFontLoader = await import(/* webpackChunkName: "webfontloader" */'webfontloader')

  webFontLoader.load({
    google: {
      families: ['Public Sans:400,600,700&display=swap'],
    },
  })
}
