// [Comun] pornirea aplicatiei Vue: Vuetify, fontul, stilurile, PageHeader
import { createApp } from 'vue'
import App from './App.vue'
import vuetify from './plugins/vuetify'
import { loadFonts } from './plugins/webfontloader'
import PageHeader from './components/PageHeader.vue'
import './styles/app.css'

loadFonts()
document.title = 'Gardă – planificarea turelor'

createApp(App)
  .use(vuetify)
  // Titlul de pagina e folosit de toate ecranele, asa ca il inregistram o singura data
  .component('PageHeader', PageHeader)
  .mount('#app')
