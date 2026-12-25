import { createApp } from "vue";
import { createPinia } from "pinia";
import PrimeVue from "primevue/config";
import Aura from "@primeuix/themes/aura";
import { definePreset } from "@primeuix/themes";
import Button from "primevue/button";
import InputText from "primevue/inputtext";
import Password from "primevue/password";
import Textarea from "primevue/textarea";
import Message from "primevue/message";
import Toast from "primevue/toast";
import ToastService from "primevue/toastservice";
import Skeleton from "primevue/skeleton";
import Tag from "primevue/tag";
import Drawer from "primevue/drawer";
import ProgressBar from "primevue/progressbar";
import App from "./App.vue";
import router from "./router";
import { useAuth } from "./stores/auth";
import "primeicons/primeicons.css";
import "./assets/style.css";

const preset = definePreset(Aura, {
  semantic: {
    primary: {
      50: "{indigo.50}",
      100: "{indigo.100}",
      200: "{indigo.200}",
      300: "{indigo.300}",
      400: "{indigo.400}",
      500: "{indigo.500}",
      600: "{indigo.600}",
      700: "{indigo.700}",
      800: "{indigo.800}",
      900: "{indigo.900}",
      950: "{indigo.950}",
    },
  },
});

const app = createApp(App);
const pinia = createPinia();
app.use(pinia);
app.use(PrimeVue, { theme: { preset, options: { darkModeSelector: false } } });
app.use(ToastService);
app.component("Button", Button);
app.component("InputText", InputText);
app.component("Password", Password);
app.component("Textarea", Textarea);
app.component("Message", Message);
app.component("Toast", Toast);
app.component("Skeleton", Skeleton);
app.component("Tag", Tag);
app.component("Drawer", Drawer);
app.component("ProgressBar", ProgressBar);
app.use(router);

window.addEventListener("session-expired", () => {
  useAuth(pinia).clearSession();
  void router.replace("/login");
});

app.mount("#app");
