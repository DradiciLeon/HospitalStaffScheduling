// Styles
import '@mdi/font/css/materialdesignicons.css'
import 'vuetify/styles'

// Vuetify
import { createVuetify } from 'vuetify'

// Tema "Garda": culorile vin din lumea spitalului
//  - fundal alb-verzui de salon, text albastru-ardezie
//  - verdele uniformelor medicale pentru actiuni (butoane, campuri active)
//  - chihlimbar pentru tura de zi, indigo pentru tura de noapte
export default createVuetify({
  theme: {
    defaultTheme: 'garda',
    themes: {
      garda: {
        dark: false,
        colors: {
          background: '#F2F5F4',
          surface: '#FFFFFF',
          primary: '#0F6B66',
          secondary: '#2B3770',
          ink: '#17303A',
          day: '#EFAF3C',
          night: '#2B3770',
          error: '#B3261E',
          warning: '#A8650F',
          success: '#2E7D4F',
          info: '#2B5F8A'
        }
      }
    }
  },

  // Aspectul implicit al componentelor, ca sa nu-l repetam in fiecare ecran
  defaults: {
    VBtn: { variant: 'flat', rounded: 'lg' },
    VTextField: { variant: 'outlined', density: 'comfortable', color: 'primary' },
    VSelect: { variant: 'outlined', density: 'comfortable', color: 'primary' },
    VAutocomplete: { variant: 'outlined', density: 'comfortable', color: 'primary' },
    VTextarea: { variant: 'outlined', density: 'comfortable', color: 'primary' },
    VCard: { variant: 'flat', rounded: 'lg', border: true },
    VChip: { variant: 'tonal' },
    VAlert: { variant: 'tonal', rounded: 'lg' }
  }
})
