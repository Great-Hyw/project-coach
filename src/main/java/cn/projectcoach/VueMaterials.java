/*
 * Decompiled with CFR 0.152.
 */
package cn.projectcoach;

import cn.projectcoach.ExerciseMaterial;
import java.util.LinkedHashMap;
import java.util.Map;

public final class VueMaterials {
    private VueMaterials() {
    }

    private static void add(Map<String, ExerciseMaterial> map, String string, String string2, String string3) {
        map.put(string, new ExerciseMaterial("Practice.vue", string2, string3));
    }

    public static Map<String, ExerciseMaterial> all() {
        LinkedHashMap<String, ExerciseMaterial> linkedHashMap = new LinkedHashMap<String, ExerciseMaterial>();
        VueMaterials.add(linkedHashMap, "vue-reactivity", "<script setup>\nimport { ref, computed, watch } from 'vue'\nconst price = ref(1.99)\nconst quantity = ref(1)\nconst message = ref('')\nconst valid = computed(() => {/*<implement>*/\n  return Number.isFinite(price.value) && price.value >= 0 && Number.isSafeInteger(quantity.value) && quantity.value > 0\n/*</implement>*/})\nconst total = computed(() => {/*<implement>*/\n  return valid.value ? (Math.round(price.value * 100) * quantity.value / 100).toFixed(2) : '\u2014'\n/*</implement>*/})\nwatch(valid, (ok) => {/*<implement>*/\n  message.value = ok ? '' : '\u8bf7\u8f93\u5165\u975e\u8d1f\u5355\u4ef7\u4e0e\u6b63\u6574\u6570\u6570\u91cf'\n/*</implement>*/}, { immediate: true })\n</script>\n<template>\n  <label>\u5355\u4ef7<input v-model.number=\"price\" type=\"number\" min=\"0\" step=\"0.01\"></label>\n  <label>\u6570\u91cf<input v-model.number=\"quantity\" type=\"number\" min=\"1\" step=\"1\"></label>\n  <p role=\"alert\">{{ message }}</p><output>{{ total }}</output>\n</template>\n", "computed \u6d3e\u751f\u603b\u989d\uff0cwatch \u53ea\u540c\u6b65\u63d0\u793a\u526f\u4f5c\u7528\uff1b\u4e5f\u53ef\u76f4\u63a5\u7528 computed \u63d0\u793a\u907f\u514d watch\u3002\u793a\u4f8b\u628a\u5355\u4ef7\u56db\u820d\u4e94\u5165\u4e3a\u5206\uff0cJS Number \u4e0d\u9002\u5408\u4efb\u610f\u7cbe\u5ea6\u8d26\u52a1\uff1b\u670d\u52a1\u7aef\u9700\u72ec\u7acb\u6821\u9a8c\u4e0e\u7cbe\u786e\u7ed3\u7b97\u3002");
        VueMaterials.add(linkedHashMap, "vue-components", "<script setup>\nimport { computed } from 'vue'\nconst props = defineProps({ modelValue: {type: Number, required: true}, min: {type: Number, default: 1}, max: {type: Number, default: 99} })\nconst emit = defineEmits(['update:modelValue'])\nconst valid = computed(() => Number.isSafeInteger(props.modelValue) && props.min <= props.max)\nfunction change(delta) {/*<implement>*/\n  if (!valid.value) return\n  const next = props.modelValue + delta\n  if (Number.isSafeInteger(next) && next >= props.min && next <= props.max) emit('update:modelValue', next)\n/*</implement>*/}\n</script>\n<template>\n  <button aria-label=\"\u51cf\u5c11\" :disabled=\"!valid || modelValue <= min\" @click=\"change(-1)\">\u2212</button>\n  <output>{{ modelValue }}</output>\n  <button aria-label=\"\u589e\u52a0\" :disabled=\"!valid || modelValue >= max\" @click=\"change(1)\">+</button>\n</template>\n", "\u7236\u7ec4\u4ef6\u7528 <Practice v-model=\"quantity\" :min=\"1\" :max=\"5\" />\uff1b\u5b50\u7ec4\u4ef6\u53ea\u53d1\u4e8b\u4ef6\uff0c\u4e0d\u4fee\u6539 prop\u3002\u8fb9\u754c\u6309\u94ae\u4e0e\u65b9\u6cd5\u53cc\u91cd\u4fdd\u62a4\uff1b\u53d7\u63a7\u7ec4\u4ef6\u9700\u8981\u7236\u7ec4\u4ef6\u54cd\u5e94\u4e8b\u4ef6\u66f4\u65b0\u503c\u3002");
        VueMaterials.add(linkedHashMap, "vue-template", "<script setup>\nimport { ref, computed } from 'vue'\nconst loading = ref(false)\nconst products = ref([{ id: 'p1', name: '<b>\u8fd9\u662f\u6587\u672c</b>', price: 199 }])\nconst visible = computed(() => {/*<implement>*/\n  return products.value.filter(p => typeof p.id === 'string' && typeof p.name === 'string')\n/*</implement>*/})\nfunction remove(id) {/*<implement>*/\n  products.value = products.value.filter(p => p.id !== id)\n/*</implement>*/}\n</script>\n<template>\n  <p v-if=\"loading\" role=\"status\">\u52a0\u8f7d\u4e2d</p>\n  <p v-else-if=\"visible.length === 0\">\u6682\u65e0\u5546\u54c1</p>\n  <ul v-else><li v-for=\"product in visible\" :key=\"product.id\">\n    {{ product.name }} <button @click=\"remove(product.id)\">\u5220\u9664</button>\n  </li></ul>\n</template>\n", "\u6a21\u677f\u63d2\u503c\u9ed8\u8ba4\u8f6c\u4e49\uff0c\u4e0d\u4f7f\u7528 v-html\uff1b\u7a33\u5b9a\u4e1a\u52a1 id \u4f5c\u4e3a key\uff0c\u4e0d\u80fd\u7528\u5217\u8868\u7d22\u5f15\u3002\u5220\u9664\u5168\u90e8\u5546\u54c1\u9a8c\u8bc1\u7a7a\u6001\uff1b\u52a0\u8f7d\u72b6\u6001\u4f18\u5148\u4e8e\u7a7a\u6001\uff0c\u771f\u5b9e\u8bf7\u6c42\u9700\u5904\u7406\u5f02\u5e38\u3002");
        VueMaterials.add(linkedHashMap, "vue-forms", "<script setup>\nimport { reactive, computed, ref } from 'vue'\nconst props = defineProps({ register: {type: Function, required: true} })\nconst form = reactive({name: '', email: ''})\nconst touched = reactive({name: false, email: false})\nconst busy = ref(false), result = ref('')\nconst errors = computed(() => {/*<implement>*/\n  return { name: form.name.trim() ? '' : '\u540d\u79f0\u5fc5\u586b', email: /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(form.email) ? '' : '\u90ae\u7bb1\u683c\u5f0f\u4e0d\u6b63\u786e' }\n/*</implement>*/})\nconst valid = computed(() => !errors.value.name && !errors.value.email)\nasync function submit() {/*<implement>*/\n  touched.name = touched.email = true\n  if (!valid.value || busy.value) return\n  busy.value = true; result.value = ''\n  try { await props.register({ name: form.name.trim(), email: form.email }); result.value = '\u6ce8\u518c\u6210\u529f' }\n  catch { result.value = '\u6ce8\u518c\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5' }\n  finally { busy.value = false }\n/*</implement>*/}\n</script>\n<template><form @submit.prevent=\"submit\">\n  <label>\u540d\u79f0<input v-model=\"form.name\" @blur=\"touched.name = true\"></label>\n  <p v-if=\"touched.name\" role=\"alert\">{{ errors.name }}</p>\n  <label>\u90ae\u7bb1<input v-model=\"form.email\" @blur=\"touched.email = true\"></label>\n  <p v-if=\"touched.email\" role=\"alert\">{{ errors.email }}</p>\n  <button :disabled=\"!valid || busy\">\u6ce8\u518c</button><p role=\"status\">{{ result }}</p>\n</form></template>\n", "\u901a\u8fc7 register prop \u6ce8\u5165\u771f\u5b9e\u670d\u52a1\u6216\u79bb\u7ebf mock\uff1b\u672c\u5730\u683c\u5f0f\u68c0\u67e5\u4e0d\u662f\u670d\u52a1\u7aef\u8ba4\u8bc1\u3002computed \u81ea\u52a8\u968f\u4fee\u6b63\u66f4\u65b0\uff0cbusy \u9632\u6b62\u5728\u9014\u91cd\u590d\u63d0\u4ea4\uff1b\u90ae\u7bb1\u6b63\u5219\u4ec5\u7528\u4e8e\u57fa\u7840\u4f53\u9a8c\uff0c\u4e0d\u58f0\u79f0\u5b8c\u6574 RFC \u6821\u9a8c\u3002");
        VueMaterials.add(linkedHashMap, "vue-lifecycle", "<script setup>\nimport { ref, onMounted, onUnmounted } from 'vue'\n// \u53ef\u79fb\u52a8\u5230 useWindowSize.js\uff1a\u6bcf\u6b21\u8c03\u7528\u521b\u5efa\u72ec\u7acb\u54cd\u5e94\u5f0f\u72b6\u6001\u3002\nfunction useWindowSize() {\n  const width = ref(0), height = ref(0)\n  function update() {/*<implement>*/\n    width.value = window.innerWidth\n    height.value = window.innerHeight\n  /*</implement>*/}\n  onMounted(() => {/*<implement>*/\n    update(); window.addEventListener('resize', update)\n  /*</implement>*/})\n  onUnmounted(() => {/*<implement>*/\n    window.removeEventListener('resize', update)\n  /*</implement>*/})\n  return {width, height}\n}\nconst { width, height } = useWindowSize()\n</script>\n<template><output>{{ width }} \u00d7 {{ height }}</output></template>\n", "\u53ea\u5728 mounted \u8bbf\u95ee window\uff0cSSR \u521d\u59cb\u5316\u4e3a0\uff1b\u8ba2\u9605\u4e0e\u79fb\u9664\u4f7f\u7528\u540c\u4e00\u51fd\u6570\u5f15\u7528\u3002\u6bcf\u5b9e\u4f8b\u72ec\u7acb ref\uff0c\u4e0d\u5728\u6a21\u5757\u9876\u5c42\u5171\u4eab\u72b6\u6001\uff1b\u6d4b\u8bd5\u5e94 spy add/removeEventListener \u5e76\u5378\u8f7d\u3002");
        VueMaterials.add(linkedHashMap, "vue-router", "<script setup>\nimport { ref, watch, onUnmounted } from 'vue'\nimport { useRoute } from 'vue-router'\nconst props = defineProps({ load: {type: Function, required: true} })\nconst route = useRoute()\nconst detail = ref(null), error = ref(''), loading = ref(false)\nlet version = 0\nasync function reload(raw) {/*<implement>*/\n  const current = ++version\n  detail.value = null; error.value = ''; loading.value = false\n  if (typeof raw !== 'string' || !/^[1-9][0-9]*$/.test(raw)) { error.value = '\u975e\u6cd5 ID'; return }\n  loading.value = true\n  try { const value = await props.load(raw); if (current === version) detail.value = value }\n  catch { if (current === version) error.value = '\u52a0\u8f7d\u5931\u8d25' }\n  finally { if (current === version) loading.value = false }\n/*</implement>*/}\nwatch(() => route.params.id, reload, { immediate: true })\nonUnmounted(() => { version++ })\n</script>\n<template><p v-if=\"loading\">\u52a0\u8f7d\u4e2d</p><p v-else-if=\"error\" role=\"alert\">{{ error }}</p><pre v-else>{{ detail }}</pre></template>\n", "\u9700 Vue Router4\uff0c\u5bbf\u4e3b\u6ce8\u518c\u8def\u7531 /users/:id\uff0cload \u6ce8\u5165\u8be6\u60c5\u8bf7\u6c42\u3002\u540c\u7ec4\u4ef6\u53c2\u6570\u53d8\u5316\u7531 watch \u91cd\u65b0\u52a0\u8f7d\uff0c\u5e8f\u53f7\u9632\u65e7\u54cd\u5e94\u8986\u76d6\u3002\u8def\u7531\u5b88\u536b\u4e0e\u767b\u5f55\u914d\u7f6e\u89c1\u8865\u5145\u6587\u4ef6\uff0c\u670d\u52a1\u7aef\u4ecd\u987b\u6388\u6743\u3002");
        VueMaterials.add(linkedHashMap, "vue-state", "<script setup>\nimport { defineStore } from 'pinia'\nimport { computed, ref } from 'vue'\n// \u5b9e\u9645\u9879\u76ee\u79fb\u81f3\u72ec\u7acb stores/cart.js\uff0c\u6240\u6709\u9875\u9762\u5bfc\u5165\u540c\u4e00 store \u5b9a\u4e49\u3002\nconst useCart = defineStore('practice-cart', () => {\n  const items = ref([])\n  const total = computed(() => items.value.reduce((sum, row) => sum + row.price * row.count, 0))\n  function add(id, price, count = 1) {/*<implement>*/\n    if (typeof id !== 'string' || !id || !Number.isSafeInteger(price) || price < 0 || !Number.isSafeInteger(count) || count <= 0) throw new Error('\u975e\u6cd5\u5546\u54c1')\n    const previous = items.value.find(row => row.id === id)\n    if (previous && previous.price !== price) throw new Error('\u4ef7\u683c\u51b2\u7a81')\n    const next = (previous?.count ?? 0) + count\n    if (!Number.isSafeInteger(next) || !Number.isSafeInteger(price * next)) throw new Error('\u6ea2\u51fa')\n    if (previous) previous.count = next\n    else items.value.push({id, price, count})\n  /*</implement>*/}\n  function logout() {/*<implement>*/\n    items.value = []\n  /*</implement>*/}\n  return { items, total, add, logout }\n})\nconst cart = useCart()\n</script>\n<template><button @click=\"cart.add('book', 199)\">\u6dfb\u52a0\u56fe\u4e66</button><output>{{ cart.total }} \u5206</output><button @click=\"cart.logout\">\u9000\u51fa\u5e76\u6e05\u7a7a</button></template>\n", "\u5bbf\u4e3b\u5148 app.use(createPinia())\uff1b\u771f\u5b9e\u8de8\u9875\u987b\u62bd\u53d6\u7edf\u4e00 store \u6a21\u5757\u3002\u9ed8\u8ba4\u4e0d\u6301\u4e45\u5316\uff0c\u5237\u65b0\u6e05\u7a7a\uff0c\u9000\u51fa\u6e05\u7a7a\uff1b\u4e0d\u4fdd\u5b58 token\u3002\u91d1\u989d\u4e3a\u5206\uff0c\u751f\u4ea7\u9700\u540c\u65f6\u68c0\u67e5\u8d2d\u7269\u8f66\u603b\u548c\u5b89\u5168\u8303\u56f4\u53ca\u670d\u52a1\u7aef\u4ef7\u683c\uff0cPinia \u72b6\u6001\u6280\u672f\u4e0a\u4ecd\u53ef\u88ab\u76f4\u63a5\u4fee\u6539\uff0c\u56e2\u961f\u7ea6\u5b9a\u4ec5\u901a\u8fc7 action\u3002");
        VueMaterials.add(linkedHashMap, "vue-testing", "<script setup>\nconst props = defineProps({modelValue: {type: Number, default: 1}, max: {type: Number, default: 3}})\nconst emit = defineEmits(['update:modelValue'])\nfunction increase() {/*<implement>*/\n  if (props.modelValue < props.max) emit('update:modelValue', props.modelValue + 1)\n/*</implement>*/}\nfunction input(event) {/*<implement>*/\n  const raw = event.target.value\n  if (raw.trim() === '') return\n  const value = Number(raw)\n  if (Number.isSafeInteger(value) && value >= 1 && value <= props.max) emit('update:modelValue', value)\n/*</implement>*/}\n</script>\n<template><input aria-label=\"\u6570\u91cf\" :value=\"modelValue\" @input=\"input\"><button :disabled=\"modelValue >= max\" @click=\"increase\">\u589e\u52a0</button></template>\n", "\u9700 Vue3+Vitest+@vue/test-utils+jsdom \u4e0e Vite Vue \u63d2\u4ef6\uff1b\u914d\u5957 Practice.spec.js \u9a8c\u8bc1\u8f93\u5165\u3001\u70b9\u51fb\u3001\u8fb9\u754c\u53ca\u5b9e\u4f8b\u9694\u79bb\uff0c\u4e0d\u8bbf\u95ee\u771f\u5b9e API\u3002\u4ec5\u7ec4\u4ef6\u4ee3\u7801\u4e0d\u7b97\u5b8c\u6210\u672c\u9898\u6d4b\u8bd5\u3002");
        VueMaterials.add(linkedHashMap, "vue-engineering", "<script setup lang=\"ts\">\nimport { ref } from 'vue'\nimport {loadUser, type User} from './api'\nconst props = defineProps<{ baseUrl: string }>()\nconst user = ref<User | null>(null), error = ref('')\nfunction decode(value: unknown): User {/*<implement>*/\n  if (typeof value !== 'object' || value === null || !('id' in value) || !('name' in value) || !Number.isSafeInteger(value.id) || typeof value.name !== 'string') throw new Error('\u975e\u6cd5\u54cd\u5e94')\n  return {id: value.id as number, name: value.name}\n/*</implement>*/}\nasync function load() {/*<implement>*/\n  error.value = ''\n  try {\n    user.value = await loadUser(props.baseUrl)\n  } catch { user.value = null; error.value = '\u52a0\u8f7d\u5931\u8d25\u6216\u54cd\u5e94\u683c\u5f0f\u9519\u8bef' }\n/*</implement>*/}\n</script>\n<template><button @click=\"load\">\u52a0\u8f7d</button><p role=\"alert\">{{ error }}</p><p>{{ user?.name }}</p></template>\n", "baseUrl \u7531\u5bbf\u4e3b import.meta.env.VITE_API_BASE_URL \u4f20\u5165\uff0c\u793a\u4f8b\u7edd\u5bf9 /api/user \u4f1a\u4ece\u6e90\u7ad9\u6839\u8def\u5f84\u8bf7\u6c42\u3002\u5b8c\u6574 API \u5c42\u5e94\u62bd\u51fa api.ts \u5e76\u914d\u7f6e vue-tsc --noEmit \u4e0e vite build\uff1b\u914d\u5957\u6587\u4ef6\u8865\u9f50\uff0cunknown \u5728\u8fd0\u884c\u65f6\u9a8c\u8bc1\u540e\u624d\u6784\u9020 User\u3002");
        VueMaterials.add(linkedHashMap, "legacy-6", "<script setup>\nimport { ref, watch, onUnmounted } from 'vue'\nconst props = defineProps({ search: {type: Function, required: true} })\nconst keyword = ref(''), results = ref([]), loading = ref(false), error = ref('')\nlet requestId = 0, controller\nasync function run(query) {/*<implement>*/\n  const id = ++requestId\n  controller?.abort(); controller = new AbortController()\n  error.value = ''; results.value = []; loading.value = false\n  if (!query.trim()) return\n  loading.value = true\n  try {\n    const data = await props.search(query, controller.signal)\n    if (id === requestId) results.value = data\n  } catch (failure) {\n    if (id === requestId && failure?.name !== 'AbortError') error.value = '\u641c\u7d22\u5931\u8d25'\n  } finally { if (id === requestId) loading.value = false }\n/*</implement>*/}\nwatch(keyword, run)\nonUnmounted(() => { requestId++; controller?.abort() })\n</script>\n<template><input v-model=\"keyword\" aria-label=\"\u641c\u7d22\"><p v-if=\"loading\">\u641c\u7d22\u4e2d</p><p role=\"alert\">{{ error }}</p><pre>{{ results }}</pre></template>\n", "search(query, signal) \u901a\u8fc7 prop \u6ce8\u5165\uff1bAbortController \u8282\u7701\u5de5\u4f5c\uff0c\u5e8f\u53f7\u4ecd\u5fc5\u8981\uff0c\u56e0\u4e3a\u5b9e\u73b0\u53ef\u80fd\u4e0d\u652f\u6301\u53d6\u6d88\u3002loading \u548c\u9519\u8bef\u4e5f\u53d7\u540c\u4e00\u5e8f\u53f7\u4fdd\u62a4\uff0c\u5378\u8f7d\u4f7f\u6240\u6709\u65e7\u56de\u8c03\u5931\u6548\uff1b\u9700\u53ef\u63a7 Promise \u4e71\u5e8f\u6d4b\u8bd5\u3002");
        VueMaterials.add(linkedHashMap, "legacy-7", "<script setup>\nimport { ref } from 'vue'\nconst props = defineProps({create: {type: Function, required: true}})\nconst text = ref(''), submitting = ref(false), succeeded = ref(false), error = ref('')\nlet requestId = crypto.randomUUID(), payload = null\nasync function submit() {/*<implement>*/\n  if (submitting.value || succeeded.value || !text.value.trim()) return\n  if (payload === null) payload = {text: text.value.trim()}\n  submitting.value = true; error.value = ''\n  try { await props.create(payload, requestId); succeeded.value = true }\n  catch { error.value = '\u63d0\u4ea4\u5931\u8d25\uff1b\u91cd\u8bd5\u5c06\u6cbf\u7528\u76f8\u540c\u8bf7\u6c42\u53f7\u4e0e\u5185\u5bb9' }\n  finally { submitting.value = false }\n/*</implement>*/}\nfunction reset() {/*<implement>*/\n  if (submitting.value) return\n  requestId = crypto.randomUUID(); payload = null; succeeded.value = false; text.value = ''; error.value = ''\n/*</implement>*/}\n</script>\n<template><input v-model=\"text\" :disabled=\"submitting || succeeded\"><button :disabled=\"submitting || succeeded\" @click=\"submit\">\u63d0\u4ea4/\u91cd\u8bd5</button><button :disabled=\"submitting\" @click=\"reset\">\u65b0\u5efa\u53e6\u4e00\u5355</button><p role=\"alert\">{{ error }}</p><p v-if=\"succeeded\">\u6210\u529f</p></template>\n", "\u7b2c\u4e00\u6b21\u63d0\u4ea4\u51bb\u7ed3\u5185\u5bb9\uff0c\u5931\u8d25\u91cd\u8bd5\u6cbf\u7528 key+\u539f\u5185\u5bb9\uff0c\u9632\u6b62\u54cd\u5e94\u4e22\u5931\u540e\u53d8\u6210\u53e6\u4e00\u5355\uff1b\u663e\u5f0f\u65b0\u5efa\u624d\u751f\u6210\u65b0 key\u3002\u8f93\u5165\u7f16\u8f91\u4e0d\u4f1a\u6539\u53d8\u5df2\u51bb\u7ed3\u91cd\u8bd5\u5185\u5bb9\uff0c\u771f\u5b9e UI \u5e94\u63d0\u793a\u6216\u9501\u5b9a\uff1b\u524d\u7aef\u72b6\u6001\u4e0d\u80fd\u8de8\u5237\u65b0/\u591a\u6807\u7b7e\u4fdd\u969c\u5e42\u7b49\uff0c\u670d\u52a1\u7aef\u552f\u4e00\u7ea6\u675f\u4ecd\u5fc5\u9700\u3002");
        linkedHashMap.put("vue-adv-debounce", new ExerciseMaterial("Practice.vue", """
<script setup>
import { ref, watch, onUnmounted } from 'vue'
const props = defineProps({ search: { type: Function, required: true }, delay: { type: Number, default: 300 } })
const keyword = ref('')
const results = ref([]), loading = ref(false), error = ref('')
let timer = null, version = 0
function run(query) {/*<implement>*/
  const current = ++version
  error.value = ''
  loading.value = true
  Promise.resolve(props.search(query))
    .then(data => { if (current === version) results.value = data })
    .catch(() => { if (current === version) { results.value = []; error.value = '搜索失败' } })
    .finally(() => { if (current === version) loading.value = false })
/*</implement>*/}
watch(keyword, (value) => {/*<implement>*/
  if (timer !== null) clearTimeout(timer)
  results.value = []; error.value = ''
  if (!value.trim()) { version++; loading.value = false; return }
  timer = setTimeout(() => { timer = null; run(value) }, props.delay)
/*</implement>*/})
onUnmounted(() => { if (timer !== null) clearTimeout(timer); version++ })
</script>
<template>
  <input v-model="keyword" aria-label="搜索">
  <p v-if="loading">搜索中</p><p role="alert">{{ error }}</p>
  <ul><li v-for="item in results" :key="item">{{ item }}</li></ul>
</template>
""", "使用 `setTimeout` 防抖，每次输入先清理旧的定时器；卸载时清理并递增 `version` 使未完成的旧响应失效。搜索前清空结果，空输入只更新状态不触发回调。"));
        linkedHashMap.put("vue-adv-pagination", new ExerciseMaterial("Practice.vue", """
<script setup>
import { ref, computed } from 'vue'
const props = defineProps({ load: { type: Function, required: true }, pageSize: { type: Number, default: 10 } })
const page = ref(1), items = ref([]), total = ref(0), loading = ref(false), error = ref('')
const pages = computed(() => Math.max(1, Math.ceil(total.value / props.pageSize)))
let version = 0
async function fetchPage(target) {/*<implement>*/
  const current = ++version
  loading.value = true; error.value = ''
  try {
    const data = await props.load(target)
    if (current !== version) return
    if (!data || !Array.isArray(data.items) || !Number.isSafeInteger(data.total) || data.total < 0) throw new Error('invalid')
    items.value = data.items; total.value = data.total; page.value = target
  } catch {
    if (current === version) error.value = '加载失败'
  } finally {
    if (current === version) loading.value = false
  }
/*</implement>*/}
async function go(delta) {/*<implement>*/
  const next = page.value + delta
  if (loading.value || next < 1 || next > pages.value) return
  await fetchPage(next)
/*</implement>*/}
fetchPage(1)
</script>
<template>
  <p v-if="error" role="alert">{{ error }}</p>
  <ul><li v-for="item in items" :key="item.id">{{ item.name }}</li></ul>
  <p>第 {{ page }} / {{ pages }} 页，共 {{ total }} 条</p>
  <button aria-label="上一页" :disabled="loading || page <= 1" @click="go(-1)">上一页</button>
  <button aria-label="下一页" :disabled="loading || page >= pages" @click="go(1)">下一页</button>
</template>
""", "`version` 请求序号在每次加载时递增，响应回来后只有最新序号才写入状态，旧响应被丢弃。`go` 中同时检查边界与 loading，避免重复触发。页码只在成功响应后更新，失败时保留原页码。"));
        linkedHashMap.put("vue-chal-undo", new ExerciseMaterial("Practice.vue", """
<script setup>
import { ref, computed, watch } from 'vue'
const props = defineProps({ initial: { type: Array, default: () => [] } })
const items = ref(clone(props.initial))
const past = ref([]), future = ref([])
function clone(list) { return Array.isArray(list) ? list.map(row => ({ id: row.id, text: row.text, done: !!row.done })) : [] }
function commit(next) {/*<implement>*/
  past.value = [...past.value, clone(items.value)]
  future.value = []
  items.value = next
/*</implement>*/}
function add(text) {/*<implement>*/
  const value = text.trim()
  if (!value) return
  commit([...items.value, { id: crypto.randomUUID(), text: value, done: false }])
/*</implement>*/}
function toggle(id) {/*<implement>*/
  commit(items.value.map(row => row.id === id ? { ...row, done: !row.done } : row))
/*</implement>*/}
function remove(id) {/*<implement>*/
  commit(items.value.filter(row => row.id !== id))
/*</implement>*/}
function undo() {/*<implement>*/
  if (!past.value.length) return
  const last = past.value[past.value.length - 1]
  past.value = past.value.slice(0, -1)
  future.value = [clone(items.value), ...future.value]
  items.value = last
/*</implement>*/}
function redo() {/*<implement>*/
  if (!future.value.length) return
  const [next, ...rest] = future.value
  future.value = rest
  past.value = [...past.value, clone(items.value)]
  items.value = next
/*</implement>*/}
watch(() => props.initial, (next) => { items.value = clone(next); past.value = []; future.value = [] })
const draft = ref('')
const depth = computed(() => past.value.length)
</script>
<template>
  <input v-model="draft" aria-label="新增"><button aria-label="添加" @click="add(draft); draft = ''">添加</button>
  <button aria-label="撤销" :disabled="!past.length" @click="undo">撤销</button>
  <button aria-label="重做" :disabled="!future.length" @click="redo">重做</button>
  <span>撤销栈 {{ depth }}</span>
  <ul><li v-for="row in items" :key="row.id"><input type="checkbox" :checked="row.done" @change="toggle(row.id)">{{ row.text }}<button @click="remove(row.id)">删除</button></li></ul>
</template>
""", "用 `past`/`future` 两个快照栈实现撤销/重做：每次 commit 前把当前列表深拷贝压入 past，同时清空 future；undo 弹出 past 顶部并把当前状态压入 future 头部；redo 反之。所有操作都通过 commit 走统一入口，props 变化时整体重置。"));
        linkedHashMap.put("vue-chal-form", new ExerciseMaterial("Practice.vue", """
<script setup>
import { reactive, computed, ref, watch } from 'vue'
const props = defineProps({ save: { type: Function, required: true }, storage: { type: Object, default: () => null } })
const step = ref(0)
const form = reactive({ name: '', email: '' })
const busy = ref(false), message = ref(''), error = ref('')
const nameError = computed(() => form.name.trim() ? '' : '姓名必填')
const emailError = computed(() => /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(form.email) ? '' : '邮箱格式不正确')
function readDraft() {/*<implement>*/
  try {
    if (!props.storage) return
    const raw = props.storage.getItem('draft')
    if (!raw) return
    const data = JSON.parse(raw)
    if (typeof data.name === 'string') form.name = data.name
    if (typeof data.email === 'string') form.email = data.email
  } catch { /* 存储不可用时忽略 */ }
/*</implement>*/}
watch(form, () => {/*<implement>*/
  try {
    if (props.storage) props.storage.setItem('draft', JSON.stringify({ name: form.name, email: form.email }))
  } catch { /* 忽略存储失败 */ }
/*</implement>*/}, { deep: true })
function next() {/*<implement>*/
  if (nameError.value) return
  step.value = 1
/*</implement>*/}
function back() { step.value = 0; error.value = '' }
async function submit() {/*<implement>*/
  if (busy.value || nameError.value || emailError.value) return
  busy.value = true; error.value = ''; message.value = ''
  try {
    await props.save({ name: form.name.trim(), email: form.email })
    form.name = ''; form.email = ''; step.value = 0; message.value = '已保存'
    try { props.storage?.removeItem('draft') } catch { /* 忽略 */ }
  } catch {
    error.value = '保存失败，请重试'
  } finally {
    busy.value = false
  }
/*</implement>*/}
readDraft()
</script>
<template>
  <form @submit.prevent="submit">
    <template v-if="step === 0">
      <label>姓名<input v-model="form.name" aria-label="姓名"></label>
      <p v-if="form.name && nameError" role="alert">{{ nameError }}</p>
      <button type="button" aria-label="下一步" :disabled="!!nameError" @click="next">下一步</button>
    </template>
    <template v-else>
      <label>邮箱<input v-model="form.email" aria-label="邮箱"></label>
      <p v-if="form.email && emailError" role="alert">{{ emailError }}</p>
      <button type="button" aria-label="上一步" @click="back">上一步</button>
      <button type="submit" aria-label="提交" :disabled="busy || !!emailError">提交</button>
    </template>
  </form>
  <p role="status">{{ message }}</p><p v-if="error" role="alert">{{ error }}</p>
</template>
""", "两步状态由 `step` 控制，姓名校验通过才能前进；`watch(form, deep)` 把草稿持久化到注入的 storage（所有存储调用都 try/catch）。提交前再次校验并防止重复提交，成功后清空表单与草稿，失败保留输入。"));
        return Map.copyOf(linkedHashMap);
    }
}

