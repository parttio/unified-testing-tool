/* Vaadin web components 25.3.5 for the Unified Report: unified-test-api/report-bundle */
(()=>{var ue=r=>r.test(navigator.userAgent),ui=r=>r.test(navigator.platform),an=r=>r.test(navigator.vendor),Ut=ue(/Android/u),pi=ue(/Chrome/u)&&an(/Google Inc/u),qa=ue(/Firefox/u),ln=ui(/^iPad/u)||ui(/^Mac/u)&&navigator.maxTouchPoints>1,dn=ui(/^iPhone/u),ct=dn||ln,ot=ue(/^((?!chrome|android).)*safari/iu),Et=(()=>{try{return document.createEvent("TouchEvent"),!0}catch{return!1}})();function Or(){if(ct){let r=window.innerHeight,t=window.innerWidth>r,i=document.documentElement.clientHeight;t&&i>r?document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom",`${i-r}px`):document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom","")}}Or();window.addEventListener("resize",Or);var pe=globalThis,fe=pe.ShadowRoot&&(pe.ShadyCSS===void 0||pe.ShadyCSS.nativeShadow)&&"adoptedStyleSheets"in Document.prototype&&"replace"in CSSStyleSheet.prototype,fi=Symbol(),Dr=new WeakMap,At=class{constructor(e,t,i){if(this._$cssResult$=!0,i!==fi)throw Error("CSSResult is not constructable. Use `unsafeCSS` or `css` instead.");this.cssText=e,this.t=t}get styleSheet(){let e=this.o,t=this.t;if(fe&&e===void 0){let i=t!==void 0&&t.length===1;i&&(e=Dr.get(t)),e===void 0&&((this.o=e=new CSSStyleSheet).replaceSync(this.cssText),i&&Dr.set(t,e))}return e}toString(){return this.cssText}},O=r=>new At(typeof r=="string"?r:r+"",void 0,fi),_=(r,...e)=>{let t=r.length===1?r[0]:e.reduce((i,s,o)=>i+(n=>{if(n._$cssResult$===!0)return n.cssText;if(typeof n=="number")return n;throw Error("Value passed to 'css' function must be a 'css' function result: "+n+". Use 'unsafeCSS' to pass non-literal values, but take care to ensure page security.")})(s)+r[o+1],r[0]);return new At(t,r,fi)},_e=(r,e)=>{if(fe)r.adoptedStyleSheets=e.map(t=>t instanceof CSSStyleSheet?t:t.styleSheet);else for(let t of e){let i=document.createElement("style"),s=pe.litNonce;s!==void 0&&i.setAttribute("nonce",s),i.textContent=t.cssText,r.appendChild(i)}},_i=fe?r=>r:r=>r instanceof CSSStyleSheet?(e=>{let t="";for(let i of e.cssRules)t+=i.cssText;return O(t)})(r):r;var{is:hn,defineProperty:cn,getOwnPropertyDescriptor:un,getOwnPropertyNames:pn,getOwnPropertySymbols:fn,getPrototypeOf:_n}=Object,me=globalThis,Fr=me.trustedTypes,mn=Fr?Fr.emptyScript:"",gn=me.reactiveElementPolyfillSupport,Wt=(r,e)=>r,mi={toAttribute(r,e){switch(e){case Boolean:r=r?mn:null;break;case Object:case Array:r=r==null?r:JSON.stringify(r)}return r},fromAttribute(r,e){let t=r;switch(e){case Boolean:t=r!==null;break;case Number:t=r===null?null:Number(r);break;case Object:case Array:try{t=JSON.parse(r)}catch{t=null}}return t}},ge=(r,e)=>!hn(r,e),Lr={attribute:!0,type:String,converter:mi,reflect:!1,useDefault:!1,hasChanged:ge};Symbol.metadata??=Symbol("metadata"),me.litPropertyMetadata??=new WeakMap;var X=class extends HTMLElement{static addInitializer(e){this._$Ei(),(this.l??=[]).push(e)}static get observedAttributes(){return this.finalize(),this._$Eh&&[...this._$Eh.keys()]}static createProperty(e,t=Lr){if(t.state&&(t.attribute=!1),this._$Ei(),this.prototype.hasOwnProperty(e)&&((t=Object.create(t)).wrapped=!0),this.elementProperties.set(e,t),!t.noAccessor){let i=Symbol(),s=this.getPropertyDescriptor(e,i,t);s!==void 0&&cn(this.prototype,e,s)}}static getPropertyDescriptor(e,t,i){let{get:s,set:o}=un(this.prototype,e)??{get(){return this[t]},set(n){this[t]=n}};return{get:s,set(n){let a=s?.call(this);o?.call(this,n),this.requestUpdate(e,a,i)},configurable:!0,enumerable:!0}}static getPropertyOptions(e){return this.elementProperties.get(e)??Lr}static _$Ei(){if(this.hasOwnProperty(Wt("elementProperties")))return;let e=_n(this);e.finalize(),e.l!==void 0&&(this.l=[...e.l]),this.elementProperties=new Map(e.elementProperties)}static finalize(){if(this.hasOwnProperty(Wt("finalized")))return;if(this.finalized=!0,this._$Ei(),this.hasOwnProperty(Wt("properties"))){let t=this.properties,i=[...pn(t),...fn(t)];for(let s of i)this.createProperty(s,t[s])}let e=this[Symbol.metadata];if(e!==null){let t=litPropertyMetadata.get(e);if(t!==void 0)for(let[i,s]of t)this.elementProperties.set(i,s)}this._$Eh=new Map;for(let[t,i]of this.elementProperties){let s=this._$Eu(t,i);s!==void 0&&this._$Eh.set(s,t)}this.elementStyles=this.finalizeStyles(this.styles)}static finalizeStyles(e){let t=[];if(Array.isArray(e)){let i=new Set(e.flat(1/0).reverse());for(let s of i)t.unshift(_i(s))}else e!==void 0&&t.push(_i(e));return t}static _$Eu(e,t){let i=t.attribute;return i===!1?void 0:typeof i=="string"?i:typeof e=="string"?e.toLowerCase():void 0}constructor(){super(),this._$Ep=void 0,this.isUpdatePending=!1,this.hasUpdated=!1,this._$Em=null,this._$Ev()}_$Ev(){this._$ES=new Promise(e=>this.enableUpdating=e),this._$AL=new Map,this._$E_(),this.requestUpdate(),this.constructor.l?.forEach(e=>e(this))}addController(e){(this._$EO??=new Set).add(e),this.renderRoot!==void 0&&this.isConnected&&e.hostConnected?.()}removeController(e){this._$EO?.delete(e)}_$E_(){let e=new Map,t=this.constructor.elementProperties;for(let i of t.keys())this.hasOwnProperty(i)&&(e.set(i,this[i]),delete this[i]);e.size>0&&(this._$Ep=e)}createRenderRoot(){let e=this.shadowRoot??this.attachShadow(this.constructor.shadowRootOptions);return _e(e,this.constructor.elementStyles),e}connectedCallback(){this.renderRoot??=this.createRenderRoot(),this.enableUpdating(!0),this._$EO?.forEach(e=>e.hostConnected?.())}enableUpdating(e){}disconnectedCallback(){this._$EO?.forEach(e=>e.hostDisconnected?.())}attributeChangedCallback(e,t,i){this._$AK(e,i)}_$ET(e,t){let i=this.constructor.elementProperties.get(e),s=this.constructor._$Eu(e,i);if(s!==void 0&&i.reflect===!0){let o=(i.converter?.toAttribute!==void 0?i.converter:mi).toAttribute(t,i.type);this._$Em=e,o==null?this.removeAttribute(s):this.setAttribute(s,o),this._$Em=null}}_$AK(e,t){let i=this.constructor,s=i._$Eh.get(e);if(s!==void 0&&this._$Em!==s){let o=i.getPropertyOptions(s),n=typeof o.converter=="function"?{fromAttribute:o.converter}:o.converter?.fromAttribute!==void 0?o.converter:mi;this._$Em=s;let a=n.fromAttribute(t,o.type);this[s]=a??this._$Ej?.get(s)??a,this._$Em=null}}requestUpdate(e,t,i,s=!1,o){if(e!==void 0){let n=this.constructor;if(s===!1&&(o=this[e]),i??=n.getPropertyOptions(e),!((i.hasChanged??ge)(o,t)||i.useDefault&&i.reflect&&o===this._$Ej?.get(e)&&!this.hasAttribute(n._$Eu(e,i))))return;this.C(e,t,i)}this.isUpdatePending===!1&&(this._$ES=this._$EP())}C(e,t,{useDefault:i,reflect:s,wrapped:o},n){i&&!(this._$Ej??=new Map).has(e)&&(this._$Ej.set(e,n??t??this[e]),o!==!0||n!==void 0)||(this._$AL.has(e)||(this.hasUpdated||i||(t=void 0),this._$AL.set(e,t)),s===!0&&this._$Em!==e&&(this._$Eq??=new Set).add(e))}async _$EP(){this.isUpdatePending=!0;try{await this._$ES}catch(t){Promise.reject(t)}let e=this.scheduleUpdate();return e!=null&&await e,!this.isUpdatePending}scheduleUpdate(){return this.performUpdate()}performUpdate(){if(!this.isUpdatePending)return;if(!this.hasUpdated){if(this.renderRoot??=this.createRenderRoot(),this._$Ep){for(let[s,o]of this._$Ep)this[s]=o;this._$Ep=void 0}let i=this.constructor.elementProperties;if(i.size>0)for(let[s,o]of i){let{wrapped:n}=o,a=this[s];n!==!0||this._$AL.has(s)||a===void 0||this.C(s,void 0,o,a)}}let e=!1,t=this._$AL;try{e=this.shouldUpdate(t),e?(this.willUpdate(t),this._$EO?.forEach(i=>i.hostUpdate?.()),this.update(t)):this._$EM()}catch(i){throw e=!1,this._$EM(),i}e&&this._$AE(t)}willUpdate(e){}_$AE(e){this._$EO?.forEach(t=>t.hostUpdated?.()),this.hasUpdated||(this.hasUpdated=!0,this.firstUpdated(e)),this.updated(e)}_$EM(){this._$AL=new Map,this.isUpdatePending=!1}get updateComplete(){return this.getUpdateComplete()}getUpdateComplete(){return this._$ES}shouldUpdate(e){return!0}update(e){this._$Eq&&=this._$Eq.forEach(t=>this._$ET(t,this[t])),this._$EM()}updated(e){}firstUpdated(e){}};X.elementStyles=[],X.shadowRootOptions={mode:"open"},X[Wt("elementProperties")]=new Map,X[Wt("finalized")]=new Map,gn?.({ReactiveElement:X}),(me.reactiveElementVersions??=[]).push("2.1.2");var vi=globalThis,Nr=r=>r,ve=vi.trustedTypes,Br=ve?ve.createPolicy("lit-html",{createHTML:r=>r}):void 0,bi="$lit$",Y=`lit$${Math.random().toFixed(9).slice(2)}$`,yi="?"+Y,vn=`<${yi}>`,ft=document,Gt=()=>ft.createComment(""),Kt=r=>r===null||typeof r!="object"&&typeof r!="function",xi=Array.isArray,qr=r=>xi(r)||typeof r?.[Symbol.iterator]=="function",gi=`[ 	
\f\r]`,qt=/<(?:(!--|\/[^a-zA-Z])|(\/?[a-zA-Z][^>\s]*)|(\/?$))/g,Hr=/-->/g,Vr=/>/g,ut=RegExp(`>|${gi}(?:([^\\s"'>=/]+)(${gi}*=${gi}*(?:[^ 	
\f\r"'\`<>=]|("|')|))|$)`,"g"),jr=/'/g,Ur=/"/g,Gr=/^(?:script|style|textarea|title)$/i,Ci=r=>(e,...t)=>({_$litType$:r,strings:e,values:t}),g=Ci(1),wi=Ci(2),tl=Ci(3),P=Symbol.for("lit-noChange"),v=Symbol.for("lit-nothing"),Wr=new WeakMap,pt=ft.createTreeWalker(ft,129);function Kr(r,e){if(!xi(r)||!r.hasOwnProperty("raw"))throw Error("invalid template strings array");return Br!==void 0?Br.createHTML(e):e}var Xr=(r,e)=>{let t=r.length-1,i=[],s,o=e===2?"<svg>":e===3?"<math>":"",n=qt;for(let a=0;a<t;a++){let l=r[a],d,c,h=-1,u=0;for(;u<l.length&&(n.lastIndex=u,c=n.exec(l),c!==null);)u=n.lastIndex,n===qt?c[1]==="!--"?n=Hr:c[1]!==void 0?n=Vr:c[2]!==void 0?(Gr.test(c[2])&&(s=RegExp("</"+c[2],"g")),n=ut):c[3]!==void 0&&(n=ut):n===ut?c[0]===">"?(n=s??qt,h=-1):c[1]===void 0?h=-2:(h=n.lastIndex-c[2].length,d=c[1],n=c[3]===void 0?ut:c[3]==='"'?Ur:jr):n===Ur||n===jr?n=ut:n===Hr||n===Vr?n=qt:(n=ut,s=void 0);let p=n===ut&&r[a+1].startsWith("/>")?" ":"";o+=n===qt?l+vn:h>=0?(i.push(d),l.slice(0,h)+bi+l.slice(h)+Y+p):l+Y+(h===-2?a:p)}return[Kr(r,o+(r[t]||"<?>")+(e===2?"</svg>":e===3?"</math>":"")),i]},Xt=class r{constructor({strings:e,_$litType$:t},i){let s;this.parts=[];let o=0,n=0,a=e.length-1,l=this.parts,[d,c]=Xr(e,t);if(this.el=r.createElement(d,i),pt.currentNode=this.el.content,t===2||t===3){let h=this.el.content.firstChild;h.replaceWith(...h.childNodes)}for(;(s=pt.nextNode())!==null&&l.length<a;){if(s.nodeType===1){if(s.hasAttributes())for(let h of s.getAttributeNames())if(h.endsWith(bi)){let u=c[n++],p=s.getAttribute(h).split(Y),f=/([.?@])?(.*)/.exec(u);l.push({type:1,index:o,name:f[2],strings:p,ctor:f[1]==="."?ye:f[1]==="?"?xe:f[1]==="@"?Ce:mt}),s.removeAttribute(h)}else h.startsWith(Y)&&(l.push({type:6,index:o}),s.removeAttribute(h));if(Gr.test(s.tagName)){let h=s.textContent.split(Y),u=h.length-1;if(u>0){s.textContent=ve?ve.emptyScript:"";for(let p=0;p<u;p++)s.append(h[p],Gt()),pt.nextNode(),l.push({type:2,index:++o});s.append(h[u],Gt())}}}else if(s.nodeType===8)if(s.data===yi)l.push({type:2,index:o});else{let h=-1;for(;(h=s.data.indexOf(Y,h+1))!==-1;)l.push({type:7,index:o}),h+=Y.length-1}o++}}static createElement(e,t){let i=ft.createElement("template");return i.innerHTML=e,i}};function _t(r,e,t=r,i){if(e===P)return e;let s=i!==void 0?t._$Co?.[i]:t._$Cl,o=Kt(e)?void 0:e._$litDirective$;return s?.constructor!==o&&(s?._$AO?.(!1),o===void 0?s=void 0:(s=new o(r),s._$AT(r,t,i)),i!==void 0?(t._$Co??=[])[i]=s:t._$Cl=s),s!==void 0&&(e=_t(r,s._$AS(r,e.values),s,i)),e}var be=class{constructor(e,t){this._$AV=[],this._$AN=void 0,this._$AD=e,this._$AM=t}get parentNode(){return this._$AM.parentNode}get _$AU(){return this._$AM._$AU}u(e){let{el:{content:t},parts:i}=this._$AD,s=(e?.creationScope??ft).importNode(t,!0);pt.currentNode=s;let o=pt.nextNode(),n=0,a=0,l=i[0];for(;l!==void 0;){if(n===l.index){let d;l.type===2?d=new Tt(o,o.nextSibling,this,e):l.type===1?d=new l.ctor(o,l.name,l.strings,this,e):l.type===6&&(d=new we(o,this,e)),this._$AV.push(d),l=i[++a]}n!==l?.index&&(o=pt.nextNode(),n++)}return pt.currentNode=ft,s}p(e){let t=0;for(let i of this._$AV)i!==void 0&&(i.strings!==void 0?(i._$AI(e,i,t),t+=i.strings.length-2):i._$AI(e[t])),t++}},Tt=class r{get _$AU(){return this._$AM?._$AU??this._$Cv}constructor(e,t,i,s){this.type=2,this._$AH=v,this._$AN=void 0,this._$AA=e,this._$AB=t,this._$AM=i,this.options=s,this._$Cv=s?.isConnected??!0}get parentNode(){let e=this._$AA.parentNode,t=this._$AM;return t!==void 0&&e?.nodeType===11&&(e=t.parentNode),e}get startNode(){return this._$AA}get endNode(){return this._$AB}_$AI(e,t=this){e=_t(this,e,t),Kt(e)?e===v||e==null||e===""?(this._$AH!==v&&this._$AR(),this._$AH=v):e!==this._$AH&&e!==P&&this._(e):e._$litType$!==void 0?this.$(e):e.nodeType!==void 0?this.T(e):qr(e)?this.k(e):this._(e)}O(e){return this._$AA.parentNode.insertBefore(e,this._$AB)}T(e){this._$AH!==e&&(this._$AR(),this._$AH=this.O(e))}_(e){this._$AH!==v&&Kt(this._$AH)?this._$AA.nextSibling.data=e:this.T(ft.createTextNode(e)),this._$AH=e}$(e){let{values:t,_$litType$:i}=e,s=typeof i=="number"?this._$AC(e):(i.el===void 0&&(i.el=Xt.createElement(Kr(i.h,i.h[0]),this.options)),i);if(this._$AH?._$AD===s)this._$AH.p(t);else{let o=new be(s,this),n=o.u(this.options);o.p(t),this.T(n),this._$AH=o}}_$AC(e){let t=Wr.get(e.strings);return t===void 0&&Wr.set(e.strings,t=new Xt(e)),t}k(e){xi(this._$AH)||(this._$AH=[],this._$AR());let t=this._$AH,i,s=0;for(let o of e)s===t.length?t.push(i=new r(this.O(Gt()),this.O(Gt()),this,this.options)):i=t[s],i._$AI(o),s++;s<t.length&&(this._$AR(i&&i._$AB.nextSibling,s),t.length=s)}_$AR(e=this._$AA.nextSibling,t){for(this._$AP?.(!1,!0,t);e!==this._$AB;){let i=Nr(e).nextSibling;Nr(e).remove(),e=i}}setConnected(e){this._$AM===void 0&&(this._$Cv=e,this._$AP?.(e))}},mt=class{get tagName(){return this.element.tagName}get _$AU(){return this._$AM._$AU}constructor(e,t,i,s,o){this.type=1,this._$AH=v,this._$AN=void 0,this.element=e,this.name=t,this._$AM=s,this.options=o,i.length>2||i[0]!==""||i[1]!==""?(this._$AH=Array(i.length-1).fill(new String),this.strings=i):this._$AH=v}_$AI(e,t=this,i,s){let o=this.strings,n=!1;if(o===void 0)e=_t(this,e,t,0),n=!Kt(e)||e!==this._$AH&&e!==P,n&&(this._$AH=e);else{let a=e,l,d;for(e=o[0],l=0;l<o.length-1;l++)d=_t(this,a[i+l],t,l),d===P&&(d=this._$AH[l]),n||=!Kt(d)||d!==this._$AH[l],d===v?e=v:e!==v&&(e+=(d??"")+o[l+1]),this._$AH[l]=d}n&&!s&&this.j(e)}j(e){e===v?this.element.removeAttribute(this.name):this.element.setAttribute(this.name,e??"")}},ye=class extends mt{constructor(){super(...arguments),this.type=3}j(e){this.element[this.name]=e===v?void 0:e}},xe=class extends mt{constructor(){super(...arguments),this.type=4}j(e){this.element.toggleAttribute(this.name,!!e&&e!==v)}},Ce=class extends mt{constructor(e,t,i,s,o){super(e,t,i,s,o),this.type=5}_$AI(e,t=this){if((e=_t(this,e,t,0)??v)===P)return;let i=this._$AH,s=e===v&&i!==v||e.capture!==i.capture||e.once!==i.once||e.passive!==i.passive,o=e!==v&&(i===v||s);s&&this.element.removeEventListener(this.name,this,i),o&&this.element.addEventListener(this.name,this,e),this._$AH=e}handleEvent(e){typeof this._$AH=="function"?this._$AH.call(this.options?.host??this.element,e):this._$AH.handleEvent(e)}},we=class{constructor(e,t,i){this.element=e,this.type=6,this._$AN=void 0,this._$AM=t,this.options=i}get _$AU(){return this._$AM._$AU}_$AI(e){_t(this,e)}},Yr={M:bi,P:Y,A:yi,C:1,L:Xr,R:be,D:qr,V:_t,I:Tt,H:mt,N:xe,U:Ce,B:ye,F:we},bn=vi.litHtmlPolyfillSupport;bn?.(Xt,Tt),(vi.litHtmlVersions??=[]).push("3.3.3");var gt=(r,e,t)=>{let i=t?.renderBefore??e,s=i._$litPart$;if(s===void 0){let o=t?.renderBefore??null;i._$litPart$=s=new Tt(e.insertBefore(Gt(),o),o,void 0,t??{})}return s._$AI(r),s};var Si=globalThis,b=class extends X{constructor(){super(...arguments),this.renderOptions={host:this},this._$Do=void 0}createRenderRoot(){let e=super.createRenderRoot();return this.renderOptions.renderBefore??=e.firstChild,e}update(e){let t=this.render();this.hasUpdated||(this.renderOptions.isConnected=this.isConnected),super.update(e),this._$Do=gt(t,this.renderRoot,this.renderOptions)}connectedCallback(){super.connectedCallback(),this._$Do?.setConnected(!0)}disconnectedCallback(){super.disconnectedCallback(),this._$Do?.setConnected(!1)}render(){return P}};b._$litElement$=!0,b.finalized=!0,Si.litElementHydrateSupport?.({LitElement:b});var yn=Si.litElementPolyfillSupport;yn?.({LitElement:b});(Si.litElementVersions??=[]).push("4.2.2");window.Vaadin||={};window.Vaadin.featureFlags||={};function xn(r){return r.replace(/-[a-z]/gu,e=>e[1].toUpperCase())}var Z={};function x(r,e="25.3.5"){if(Object.defineProperty(r,"version",{get(){return e}}),r.experimental){let i=typeof r.experimental=="string"?r.experimental:`${xn(r.is.split("-").slice(1).join("-"))}Component`;if(!window.Vaadin.featureFlags[i]&&!Z[i]){Z[i]=new Set,Z[i].add(r),Object.defineProperty(window.Vaadin.featureFlags,i,{get(){return Z[i].size===0},set(s){s&&Z[i].size>0&&(Z[i].forEach(o=>{customElements.define(o.is,o)}),Z[i].clear())}});return}else if(Z[i]){Z[i].add(r);return}}let t=customElements.get(r.is);if(!t)customElements.define(r.is,r);else{let i=t.version;i&&r.version&&i===r.version?console.warn(`The component ${r.is} has been loaded twice`):console.error(`Tried to define ${r.is} version ${r.version} when version ${t.version} is already in use. Something will probably break.`)}}var Zr=function(){};var Qr=0,Jr=0,It=[],Ei=!1;function Cn(){Ei=!1;let r=It.length;for(let e=0;e<r;e++){let t=It[e];if(t)try{t()}catch(i){setTimeout(()=>{throw i})}}It.splice(0,r),Jr+=r}var D={after(r){return{run(e){return window.setTimeout(e,r)},cancel(e){window.clearTimeout(e)}}},run(r,e){return window.setTimeout(r,e)},cancel(r){window.clearTimeout(r)}};var N={run(r){return window.requestAnimationFrame(r)},cancel(r){window.cancelAnimationFrame(r)}};var Se={run(r){return window.requestIdleCallback?window.requestIdleCallback(r):window.setTimeout(r,16)},cancel(r){window.cancelIdleCallback?window.cancelIdleCallback(r):window.clearTimeout(r)}};var k={run(r){Ei||(Ei=!0,queueMicrotask(()=>Cn())),It.push(r);let e=Qr;return Qr+=1,e},cancel(r){let e=r-Jr;if(e>=0){if(!It[e])throw new Error(`invalid async handle: ${r}`);It[e]=null}}};var Yt=new Set,m=class r{static debounce(e,t,i){return e instanceof r?e._cancelAsync():e=new r,e.setConfig(t,i),e}constructor(){this._asyncModule=null,this._callback=null,this._timer=null}setConfig(e,t){this._asyncModule=e,this._callback=t,this._timer=this._asyncModule.run(()=>{this._timer=null,Yt.delete(this),this._callback()})}cancel(){this.isActive()&&(this._cancelAsync(),Yt.delete(this))}_cancelAsync(){this.isActive()&&(this._asyncModule.cancel(this._timer),this._timer=null)}flush(){this.isActive()&&(this.cancel(),this._callback())}isActive(){return this._timer!=null}};function Ee(r){Yt.add(r)}function wn(){let r=!!Yt.size;return Yt.forEach(e=>{try{e.flush()}catch(t){setTimeout(()=>{throw t})}}),r}var vt=()=>{let r;do r=wn();while(r)};var Q=[];function Ai(r,e,t=r.getAttribute("dir")){e?r.setAttribute("dir",e):t!=null&&r.removeAttribute("dir")}function Ti(){return document.documentElement.getAttribute("dir")}function Sn(){let r=Ti();Q.forEach(e=>{Ai(e,r)})}var En=new MutationObserver(Sn);En.observe(document.documentElement,{attributes:!0,attributeFilter:["dir"]});var q=r=>class extends r{static get properties(){return{dir:{type:String,value:"",reflectToAttribute:!0,converter:{fromAttribute:t=>t||"",toAttribute:t=>t===""?null:t}}}}get __isRTL(){return this.getAttribute("dir")==="rtl"}connectedCallback(){super.connectedCallback(),(!this.hasAttribute("dir")||this.__restoreSubscription)&&(this.__subscribe(),Ai(this,Ti(),null))}attributeChangedCallback(t,i,s){if(super.attributeChangedCallback(t,i,s),t!=="dir")return;let o=Ti(),n=s===o&&Q.indexOf(this)===-1,a=!s&&i&&Q.indexOf(this)===-1;n||a?(this.__subscribe(),Ai(this,o,s)):s!==o&&i===o&&this.__unsubscribe()}disconnectedCallback(){super.disconnectedCallback(),this.__restoreSubscription=Q.includes(this),this.__unsubscribe()}_valueToNodeAttribute(t,i,s){s==="dir"&&i===""&&!t.hasAttribute("dir")||super._valueToNodeAttribute(t,i,s)}_attributeToProperty(t,i,s){t==="dir"&&!i?this.dir="":super._attributeToProperty(t,i,s)}__subscribe(){Q.includes(this)||Q.push(this)}__unsubscribe(){Q.includes(this)&&Q.splice(Q.indexOf(this),1)}};window.Vaadin||(window.Vaadin={});window.Vaadin.registrations||(window.Vaadin.registrations=[]);window.Vaadin.developmentModeCallback||(window.Vaadin.developmentModeCallback={});window.Vaadin.developmentModeCallback["vaadin-usage-statistics"]=function(){Zr()};var Ii,ts=new Set,z=r=>class extends q(r){static _ensureRegistrations(){let{is:t}=this;if(t&&!ts.has(t)){window.Vaadin.registrations.push(this),ts.add(t);let i=window.Vaadin.developmentModeCallback;i&&(Ii=m.debounce(Ii,Se,()=>{i["vaadin-usage-statistics"]()}),Ee(Ii))}}constructor(){super(),document.doctype===null&&console.warn('Vaadin components require the "standards mode" declaration. Please add <!DOCTYPE html> to the HTML document.'),this.constructor._ensureRegistrations()}};var es=new WeakMap;function An(r,e){let t=e;for(;t;){if(es.get(t)===r)return!0;t=Object.getPrototypeOf(t)}return!1}function E(r){return e=>{if(An(r,e))return e;let t=r(e);return es.set(t,r),t}}function bt(r,e){return r.split(".").reduce((t,i)=>t?t[i]:void 0,e)}function is(r,e,t){let i=r.split("."),s=i.pop(),o=i.reduce((n,a)=>n[a],t);o[s]=e}var Mi={},Tn=/([A-Z])/gu;function rs(r){return Mi[r]||(Mi[r]=r.replace(Tn,"-$1").toLowerCase()),Mi[r]}function ss(r){return r[0].toUpperCase()+r.substring(1)}function ki(r){let[e,t]=r.split("("),i=t.replace(")","").split(",").map(s=>s.trim());return{method:e,observerProps:i}}function zi(r,e){return Object.prototype.hasOwnProperty.call(r,e)||(r[e]=new Map(r[e])),r[e]}var In=r=>{class e extends r{static enabledWarnings=[];static createProperty(i,s){[String,Boolean,Number,Array].includes(s)&&(s={type:s}),s?.reflectToAttribute&&(s.reflect=!0),super.createProperty(i,s)}static getOrCreateMap(i){return zi(this,i)}static finalize(){if(window.litIssuedWarnings&&(window.litIssuedWarnings.add("no-override-create-property"),window.litIssuedWarnings.add("no-override-get-property-descriptor")),super.finalize(),Array.isArray(this.observers)){let i=this.getOrCreateMap("__complexObservers");this.observers.forEach(s=>{let{method:o,observerProps:n}=ki(s);i.set(o,n)})}}static addCheckedInitializer(i){super.addInitializer(s=>{s instanceof this&&i(s)})}static getPropertyDescriptor(i,s,o){let n=super.getPropertyDescriptor(i,s,o),a=n;if(this.getOrCreateMap("__propKeys").set(i,s),o.sync&&(a={get:n.get,set(l){let d=this[i];ge(l,d)&&(this[s]=l,this.requestUpdate(i,d,o),this.hasUpdated&&this.performUpdate())},configurable:!0,enumerable:!0}),o.readOnly){let l=a.set;this.addCheckedInitializer(d=>{d[`_set${ss(i)}`]=function(c){l.call(d,c)}}),a={get:a.get,set(){},configurable:!0,enumerable:!0}}if("value"in o&&this.addCheckedInitializer(l=>{let d=typeof o.value=="function"?o.value.call(l):o.value;o.readOnly?l[`_set${ss(i)}`](d):l[i]=d}),o.observer){let l=o.observer;this.getOrCreateMap("__observers").set(i,l),this.addCheckedInitializer(d=>{d[l]||console.warn(`observer method ${l} not defined`)})}if(o.notify){if(!this.__notifyProps)this.__notifyProps=new Set;else if(!this.hasOwnProperty("__notifyProps")){let l=this.__notifyProps;this.__notifyProps=new Set(l)}this.__notifyProps.add(i)}if(o.computed){let l=`__assignComputed${i}`,d=ki(o.computed);this.prototype[l]=function(...c){this[i]=this[d.method](...c)},this.getOrCreateMap("__computedObservers").set(l,d.observerProps)}return o.attribute||(o.attribute=rs(i)),a}static get polylitConfig(){return{asyncFirstRender:!1}}connectedCallback(){super.connectedCallback();let{polylitConfig:i}=this.constructor;!this.hasUpdated&&!i.asyncFirstRender&&this.performUpdate()}firstUpdated(){super.firstUpdated(),this.$||(this.$={}),this.renderRoot.querySelectorAll("[id]").forEach(i=>{this.$[i.id]=i})}ready(){}willUpdate(i){this.constructor.__computedObservers&&this.__runComplexObservers(i,this.constructor.__computedObservers)}updated(i){let s=this.__isReadyInvoked;this.__isReadyInvoked=!0,this.constructor.__observers&&this.__runObservers(i,this.constructor.__observers),this.constructor.__complexObservers&&this.__runComplexObservers(i,this.constructor.__complexObservers),this.__dynamicPropertyObservers&&this.__runDynamicObservers(i,this.__dynamicPropertyObservers),this.__dynamicMethodObservers&&this.__runComplexObservers(i,this.__dynamicMethodObservers),this.constructor.__notifyProps&&this.__runNotifyProps(i,this.constructor.__notifyProps),s||this.ready()}setProperties(i){Object.entries(i).forEach(([s,o])=>{let n=this.constructor.__propKeys.get(s),a=this[n];this[n]=o,this.requestUpdate(s,a)}),this.hasUpdated&&this.performUpdate()}_createMethodObserver(i){let s=zi(this,"__dynamicMethodObservers"),{method:o,observerProps:n}=ki(i);s.set(o,n)}_createPropertyObserver(i,s){zi(this,"__dynamicPropertyObservers").set(s,i)}__runComplexObservers(i,s){s.forEach((o,n)=>{o.some(a=>i.has(a))&&(this[n]?this[n](...o.map(a=>this[a])):console.warn(`observer method ${n} not defined`))})}__runDynamicObservers(i,s){s.forEach((o,n)=>{i.has(o)&&this[n]&&this[n](this[o],i.get(o))})}__runObservers(i,s){i.forEach((o,n)=>{let a=s.get(n);a!==void 0&&this[a]&&this[a](this[n],o)})}__runNotifyProps(i,s){i.forEach((o,n)=>{s.has(n)&&this.dispatchEvent(new CustomEvent(`${rs(n)}-changed`,{detail:{value:this[n]}}))})}_get(i,s){return bt(i,s)}_set(i,s,o){is(i,s,o)}}return e},C=E(In);function Ae(r){try{CSS.registerProperty(r)}catch(e){if(e instanceof DOMException&&e.name==="InvalidModificationError")console.warn(`The CSS property ${r.name} has already been registered.`);else throw e}}var os=(r,...e)=>{let t=document.createElement("style");t.id=r,t.textContent=e.map(i=>i.toString()).join(`
`),document.head.insertAdjacentElement("afterbegin",t)};var Te=class r extends EventTarget{#t;#e=new Set;#i;#r=!1;constructor(e){super(),this.#t=e,this.#i=new CSSStyleSheet}#o(e){let{propertyName:t}=e;this.#e.has(t)&&this.dispatchEvent(new CustomEvent("property-changed",{detail:{propertyName:t}}))}observe(e){this.connect(),!this.#e.has(e)&&(this.#e.add(e),this.#i.replaceSync(`
      :root::before, :host::before {
        content: '' !important;
        position: absolute !important;
        top: -9999px !important;
        left: -9999px !important;
        visibility: hidden !important;
        transition: 1ms allow-discrete step-end !important;
        transition-property: ${[...this.#e].join(", ")} !important;
      }
    `))}connect(){this.#r||(this.#t.adoptedStyleSheets.unshift(this.#i),this.#s.addEventListener("transitionstart",e=>this.#o(e)),this.#s.addEventListener("transitionend",e=>this.#o(e)),this.#r=!0)}disconnect(){this.#e.clear(),this.#t.adoptedStyleSheets=this.#t.adoptedStyleSheets.filter(e=>e!==this.#i),this.#s.removeEventListener("transitionstart",this.#o),this.#s.removeEventListener("transitionend",this.#o),this.#r=!1}get#s(){return this.#t.documentElement??this.#t.host}static for(e){return e.__cssPropertyObserver||=new r(e),e.__cssPropertyObserver}};function Mn(r){let{baseStyles:e,themeStyles:t,elementStyles:i,lumoInjector:s}=r.constructor,o=r.__lumoStyleSheet;return o?[...s.includeBaseStyles?e??i:[],o,...t??[]]:i}function Pi(r){_e(r.shadowRoot,Mn(r))}function $i(r,e){r.__lumoStyleSheet=e,Pi(r)}function Ie(r){r.__lumoStyleSheet=void 0,Pi(r)}var ns=new Set;function Ri(r){ns.has(r)||(ns.add(r),console.warn(r))}var as=new WeakMap;function ls(r){try{return r.media.mediaText}catch{return Ri('[LumoInjector] Browser denied to access property "mediaText" for some CSS rules, so they were skipped.'),""}}function kn(r){try{return r.cssRules}catch{return Ri('[LumoInjector] Browser denied to access property "cssRules" for some CSS stylesheets, so they were skipped.'),[]}}function ds(r,e={tags:new Map,modules:new Map}){for(let t of kn(r)){if(t instanceof CSSImportRule){let i=ls(t);i.startsWith("lumo_")?e.modules.set(i,[...t.styleSheet.cssRules]):ds(t.styleSheet,e);continue}if(t instanceof CSSMediaRule){let i=ls(t);i.startsWith("lumo_")&&e.modules.set(i,[...t.cssRules]);continue}if(t instanceof CSSStyleRule&&t.cssText.includes("-inject")){for(let i of t.style){let s=i.match(/^--_lumo-(.*)-inject-modules$/u)?.[1];if(!s)continue;let o=t.style.getPropertyValue(i);e.tags.set(s,o.split(",").map(n=>n.trim().replace(/'|"/gu,"")))}continue}}return e}function hs(r){let e=new Map,t=new Map;for(let i of r){let s=as.get(i);s||(s=ds(i),as.set(i,s)),e=new Map([...e,...s.tags]),t=new Map([...t,...s.modules])}return{tags:e,modules:t}}function Oi(r){return`--_lumo-${r.is}-inject`}var Me=class{#t;#e;#i=new Map;#r=new Map;constructor(e=document){this.#t=e,this.handlePropertyChange=this.handlePropertyChange.bind(this),this.#e=Te.for(e),this.#e.addEventListener("property-changed",this.handlePropertyChange)}disconnect(){this.#e.removeEventListener("property-changed",this.handlePropertyChange),this.#i.clear(),this.#r.values().forEach(e=>e.forEach(Ie))}forceUpdate(){for(let e of this.#i.keys())this.#s(e)}componentConnected(e){let{lumoInjector:t}=e.constructor,{is:i}=t;this.#r.set(i,this.#r.get(i)??new Set),this.#r.get(i).add(e);let s=this.#i.get(i);if(s){s.cssRules.length>0&&$i(e,s);return}this.#o(i);let o=Oi(t);this.#e.observe(o)}componentDisconnected(e){let{is:t}=e.constructor.lumoInjector;this.#r.get(t)?.delete(e),Ie(e)}handlePropertyChange(e){let{propertyName:t}=e.detail,i=t.match(/^--_lumo-(.*)-inject$/u)?.[1];i&&this.#s(i)}#o(e){this.#i.set(e,new CSSStyleSheet),this.#s(e)}#s(e){let{tags:t,modules:i}=hs(this.#n),s=(t.get(e)??[]).flatMap(n=>i.get(n)??[]).map(n=>n.cssText).join(`
`),o=this.#i.get(e);o.replaceSync(s),this.#r.get(e)?.forEach(n=>{s?$i(n,o):Ie(n)})}get#n(){let e=new Set;for(let t of[this.#t,document])e=e.union(new Set(t.styleSheets)),e=e.union(new Set(t.adoptedStyleSheets));return[...e]}};var cs=new Set;function us(r){let e=r.getRootNode();return e.host&&e.host.constructor.version?us(e.host):e}var w=r=>class extends r{static finalize(){super.finalize();let t=Oi(this.lumoInjector);this.is&&!cs.has(t)&&(cs.add(t),Ae({name:t,syntax:"<number>",inherits:!0,initialValue:"0"}))}static get lumoInjector(){return{is:this.is,includeBaseStyles:!1}}connectedCallback(){super.connectedCallback();let t=us(this);t.__lumoInjectorDisabled||this.isConnected&&(t.__lumoInjector||=new Me(t),this.__lumoInjector=t.__lumoInjector,this.__lumoInjector.componentConnected(this))}disconnectedCallback(){super.disconnectedCallback(),this.__lumoInjector&&(this.__lumoInjector.componentDisconnected(this),this.__lumoInjector=void 0)}};var ps=r=>class extends r{static get properties(){return{_theme:{type:String,readOnly:!0}}}static get observedAttributes(){return[...super.observedAttributes,"theme"]}attributeChangedCallback(t,i,s){super.attributeChangedCallback(t,i,s),t==="theme"&&this._set_theme(s)}};var Di=[],zn=new Set,Pn=new Set;function $n(r){return r&&Object.prototype.hasOwnProperty.call(r,"__themes")}function Rn(r,e){return(r||"").split(" ").some(t=>new RegExp(`^${t.split("*").join(".*")}$`,"u").test(e))}function On(r){return r.map(e=>e.cssText).join(`
`)}var Dn="vaadin-themable-mixin-style";function Fn(r,e){let t=document.createElement("style");t.id=Dn,t.textContent=On(r),e.content.appendChild(t)}function Ln(r=""){let e=0;return r.startsWith("lumo-")||r.startsWith("material-")?e=1:r.startsWith("vaadin-")&&(e=2),e}function fs(r){let e=[];return r.include&&[].concat(r.include).forEach(t=>{let i=Di.find(s=>s.moduleId===t);i?e.push(...fs(i),...i.styles):console.warn(`Included moduleId ${t} not found in style registry`)},r.styles),e}function Nn(r){let e=`${r}-default-theme`,t=Di.filter(i=>i.moduleId!==e&&Rn(i.themeFor,r)).map(i=>({...i,styles:[...fs(i),...i.styles],includePriority:Ln(i.moduleId)})).sort((i,s)=>s.includePriority-i.includePriority);return t.length>0?t:Di.filter(i=>i.moduleId===e)}var S=r=>class extends ps(r){constructor(){super(),zn.add(new WeakRef(this))}static finalize(){if(super.finalize(),this.is&&Pn.add(this.is),this.elementStyles)return;let t=this.prototype._template;!t||$n(this)||Fn(this.getStylesForThis(),t)}static finalizeStyles(t){return this.baseStyles=t?[t].flat(1/0):[],this.themeStyles=this.getStylesForThis(),[...this.baseStyles,...this.themeStyles]}static getStylesForThis(){let t=r.__themes||[],i=Object.getPrototypeOf(this.prototype),s=(i?i.constructor.__themes:[])||[];this.__themes=[...t,...s,...Nn(this.is)];let o=this.__themes.flatMap(n=>n.styles);return o.filter((n,a)=>a===o.lastIndexOf(n))}};["--vaadin-text-color","--vaadin-text-color-disabled","--vaadin-text-color-secondary","--vaadin-border-color","--vaadin-border-color-secondary","--vaadin-background-color"].forEach(r=>{Ae({name:r,syntax:"<color>",inherits:!0,initialValue:"transparent"})});os("vaadin-base",_`
    @layer vaadin.base {
      html {
        /* Background color */
        --vaadin-background-color: light-dark(#fff, #222);

        /* Container colors */
        --vaadin-background-container: color-mix(in oklab, var(--vaadin-text-color) 5%, var(--vaadin-background-color));
        --vaadin-background-container-strong: color-mix(
          in oklab,
          var(--vaadin-text-color) 10%,
          var(--vaadin-background-color)
        );

        /* Border colors */
        --vaadin-border-color-secondary: color-mix(in oklab, var(--vaadin-text-color) 24%, transparent);
        --vaadin-border-color: color-mix(in oklab, var(--vaadin-text-color) 48%, transparent); /* Above 3:1 contrast */

        /* Text colors */
        /* Above 3:1 contrast */
        --vaadin-text-color-disabled: color-mix(in oklab, var(--vaadin-text-color) 48%, transparent);
        /* Above 4.5:1 contrast */
        --vaadin-text-color-secondary: color-mix(in oklab, var(--vaadin-text-color) 68%, transparent);
        /* Above 7:1 contrast */
        --vaadin-text-color: light-dark(#1f1f1f, white);

        /* Padding */
        --vaadin-padding-xs: 6px;
        --vaadin-padding-s: 8px;
        --vaadin-padding-m: 12px;
        --vaadin-padding-l: 16px;
        --vaadin-padding-xl: 24px;
        --vaadin-padding-block-container: var(--vaadin-padding-xs);
        --vaadin-padding-inline-container: var(--vaadin-padding-s);

        /* Gap/spacing */
        --vaadin-gap-xs: 6px;
        --vaadin-gap-s: 8px;
        --vaadin-gap-m: 12px;
        --vaadin-gap-l: 16px;
        --vaadin-gap-xl: 24px;

        /* Border radius */
        --vaadin-radius-s: 3px;
        --vaadin-radius-m: 6px;
        --vaadin-radius-l: 12px;

        /* Focus outline */
        --vaadin-focus-ring-width: 2px;
        --vaadin-focus-ring-color: var(--vaadin-text-color);

        /* Icons, used as mask-image */
        --_vaadin-icon-arrow-up: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m5 12 7-7 7 7"/><path d="M12 19V5"/></svg>');
        --_vaadin-icon-calendar: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8 2v4"/><path d="M16 2v4"/><rect width="18" height="18" x="3" y="4" rx="2"/><path d="M3 10h18"/></svg>');
        --_vaadin-icon-checkmark: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" /></svg>');
        --_vaadin-icon-checkmark-small: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="3.5" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" /></svg>');
        --_vaadin-icon-chevron-down: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m6 9 6 6 6-6"/></svg>');
        --_vaadin-icon-chevron-right: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m9 18 6-6-6-6"/></svg>');
        --_vaadin-icon-clock: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 6v6l4 2"/><circle cx="12" cy="12" r="10"/></svg>');
        --_vaadin-icon-cross: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18 18 6M6 6l12 12" /></svg>');
        --_vaadin-icon-cross-small: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="3.5" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18 18 6M6 6l12 12" /></svg>');
        --_vaadin-icon-drag: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"><path d="M11 7c0 .82843-.6716 1.5-1.5 1.5C8.67157 8.5 8 7.82843 8 7s.67157-1.5 1.5-1.5c.8284 0 1.5.67157 1.5 1.5Zm0 5c0 .8284-.6716 1.5-1.5 1.5-.82843 0-1.5-.6716-1.5-1.5s.67157-1.5 1.5-1.5c.8284 0 1.5.6716 1.5 1.5Zm0 5c0 .8284-.6716 1.5-1.5 1.5-.82843 0-1.5-.6716-1.5-1.5s.67157-1.5 1.5-1.5c.8284 0 1.5.6716 1.5 1.5Zm5-10c0 .82843-.6716 1.5-1.5 1.5S13 7.82843 13 7s.6716-1.5 1.5-1.5S16 6.17157 16 7Zm0 5c0 .8284-.6716 1.5-1.5 1.5S13 12.8284 13 12s.6716-1.5 1.5-1.5 1.5.6716 1.5 1.5Zm0 5c0 .8284-.6716 1.5-1.5 1.5S13 17.8284 13 17s.6716-1.5 1.5-1.5 1.5.6716 1.5 1.5Z" fill="currentColor"/></svg>');
        --_vaadin-icon-ellipsis: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/><circle cx="5" cy="12" r="1"/></svg>');
        --_vaadin-icon-eye: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 0 1 0-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178Z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z" /></svg>');
        --_vaadin-icon-eye-slash: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M3.98 8.223A10.477 10.477 0 0 0 1.934 12C3.226 16.338 7.244 19.5 12 19.5c.993 0 1.953-.138 2.863-.395M6.228 6.228A10.451 10.451 0 0 1 12 4.5c4.756 0 8.773 3.162 10.065 7.498a10.522 10.522 0 0 1-4.293 5.774M6.228 6.228 3 3m3.228 3.228 3.65 3.65m7.894 7.894L21 21m-3.228-3.228-3.65-3.65m0 0a3 3 0 1 0-4.243-4.243m4.242 4.242L9.88 9.88" /></svg>');
        --_vaadin-icon-file: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z"/><path d="M14 2v4a2 2 0 0 0 2 2h4"/></svg>');
        --_vaadin-icon-fullscreen: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M3.75 3.75v4.5m0-4.5h4.5m-4.5 0L9 9M3.75 20.25v-4.5m0 4.5h4.5m-4.5 0L9 15M20.25 3.75h-4.5m4.5 0v4.5m0-4.5L15 9m5.25 11.25h-4.5m4.5 0v-4.5m0 4.5L15 15" /></svg>');
        --_vaadin-icon-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="3" rx="2" ry="2"/><circle cx="9" cy="9" r="2"/><path d="m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"/></svg>');
        --_vaadin-icon-link: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg>');
        --_vaadin-icon-menu: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5" /></svg>');
        --_vaadin-icon-minus: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/></svg>');
        --_vaadin-icon-paper-airplane: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 12 3.269 3.125A59.769 59.769 0 0 1 21.485 12 59.768 59.768 0 0 1 3.27 20.875L5.999 12Zm0 0h7.5" /></svg>');
        --_vaadin-icon-pen: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z"/><path d="m15 5 4 4"/></svg>');
        --_vaadin-icon-play: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M5.25 5.653c0-.856.917-1.398 1.667-.986l11.54 6.347a1.125 1.125 0 0 1 0 1.972l-11.54 6.347a1.125 1.125 0 0 1-1.667-.986V5.653Z" /></svg>');
        --_vaadin-icon-plus: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="M12 5v14"/></svg>');
        --_vaadin-icon-redo: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 7v6h-6"/><path d="M3 17a9 9 0 0 1 9-9 9 9 0 0 1 6 2.3l3 2.7"/></svg>');
        --_vaadin-icon-refresh: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"><path d="M22 10C22 10 19.995 7.26822 18.3662 5.63824C16.7373 4.00827 14.4864 3 12 3C7.02944 3 3 7.02944 3 12C3 16.9706 7.02944 21 12 21C16.1031 21 19.5649 18.2543 20.6482 14.5M22 10V4M22 10H16" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>');
        --_vaadin-icon-resize: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><path fill-rule="evenodd" clip-rule="evenodd" d="M18.5303 7.46967c.2929.29289.2929.76777 0 1.06066L8.53033 18.5304c-.29289.2929-.76777.2929-1.06066 0s-.29289-.7678 0-1.0607L17.4697 7.46967c.2929-.29289.7677-.29289 1.0606 0Zm0 4.50003c.2929.2929.2929.7678 0 1.0607l-5.5 5.5c-.2929.2928-.7677.2928-1.0606 0-.2929-.2929-.2929-.7678 0-1.0607l5.4999-5.5c.2929-.2929.7678-.2929 1.0607 0Zm0 4.5c.2929.2928.2929.7677 0 1.0606l-1 1.0001c-.2929.2928-.7677.2929-1.0606 0-.2929-.2929-.2929-.7678 0-1.0607l1-1c.2929-.2929.7677-.2929 1.0606 0Z" fill="currentColor"/></svg>');
        --_vaadin-icon-slash: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"><rect x="13.7812" y="4.22583" width="1.5" height="16" rx="0.75" transform="rotate(20 13.7812 4.22583)" fill="currentColor"/></svg>');
        --_vaadin-icon-sort: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="8" height="12" viewBox="0 0 8 12" fill="none"><path d="M7.49854 6.99951C7.92795 6.99951 8.15791 7.50528 7.87549 7.82861L4.37646 11.8296C4.17728 12.0571 3.82272 12.0571 3.62354 11.8296L0.125488 7.82861C-0.157248 7.50531 0.0719873 6.99956 0.501465 6.99951H7.49854ZM3.62354 0.17041C3.82275 -0.0573875 4.17725 -0.0573848 4.37646 0.17041L7.87549 4.17041C8.15825 4.49373 7.92806 5.00049 7.49854 5.00049L0.501465 4.99951C0.0719873 4.99946 -0.157248 4.49371 0.125488 4.17041L3.62354 0.17041Z" fill="black"/></svg>');
        --_vaadin-icon-undo: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 7v6h6"/><path d="M21 17a9 9 0 0 0-9-9 9 9 0 0 0-6 2.3L3 13"/></svg>');
        --_vaadin-icon-upload: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="m17 8-5-5-5 5"/><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/></svg>');
        --_vaadin-icon-user: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>');
        --_vaadin-icon-warn: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3"/><path d="M12 9v4"/><path d="M12 17h.01"/></svg>');

        /* Cursors for interactive elements */
        --vaadin-clickable-cursor: pointer;
        --vaadin-disabled-cursor: not-allowed;

        /* Use units so that the values can be used in calc() */
        --safe-area-inset-top: env(safe-area-inset-top, 0px);
        --safe-area-inset-right: env(safe-area-inset-right, 0px);
        --safe-area-inset-bottom: env(safe-area-inset-bottom, 0px);
        --safe-area-inset-left: env(safe-area-inset-left, 0px);
        --safe-area-inset-inline-start: var(--safe-area-inset-left);
        --safe-area-inset-inline-end: var(--safe-area-inset-right);

        &:dir(rtl) {
          --safe-area-inset-inline-start: var(--safe-area-inset-right);
          --safe-area-inset-inline-end: var(--safe-area-inset-left);
        }
      }

      @supports not (color: hsl(0 0 0)) {
        html {
          --_vaadin-safari-17-deg: 1deg;
        }
      }

      @media (forced-colors: active) {
        html {
          --vaadin-background-color: Canvas;
          --vaadin-border-color: CanvasText;
          --vaadin-border-color-secondary: CanvasText;
          --vaadin-text-color-disabled: CanvasText;
          --vaadin-text-color-secondary: CanvasText;
          --vaadin-text-color: CanvasText;
          --vaadin-icon-color: CanvasText;
          --vaadin-focus-ring-color: Highlight;
        }
      }
    }
  `);var _s=_`
  :host {
    display: block;
    box-sizing: border-box;
    height: 100%;
    --vaadin-app-layout-transition-duration: 0s;
    transition: padding var(--vaadin-app-layout-transition-duration) cubic-bezier(0.78, 0, 0.22, 1);
    --_vaadin-app-layout-drawer-width: var(--vaadin-app-layout-drawer-width, auto);
    --vaadin-app-layout-touch-optimized: false;
    --vaadin-app-layout-navbar-offset-top: var(--_vaadin-app-layout-navbar-offset-size);
    --vaadin-app-layout-navbar-offset-bottom: var(--_vaadin-app-layout-navbar-offset-size-bottom);
    --vaadin-app-layout-drawer-offset-left: 0px;
    padding-top: var(--vaadin-app-layout-navbar-offset-top);
    padding-bottom: var(--vaadin-app-layout-navbar-offset-bottom);
    padding-inline-start: var(--vaadin-app-layout-drawer-offset-left);
  }

  :host([hidden]),
  [hidden] {
    display: none !important;
  }

  @media (prefers-reduced-motion: no-preference) {
    :host(:not([no-anim])) {
      --vaadin-app-layout-transition-duration: 300ms;
    }
  }

  :host([drawer-opened]) {
    --vaadin-app-layout-drawer-offset-left: var(--_vaadin-app-layout-drawer-offset-size);
  }

  :host([overlay]) {
    --vaadin-app-layout-drawer-offset-left: 0px;
  }

  :host(:not([no-scroll])) [part~='content'] {
    overflow: auto;
  }

  [part~='content'] {
    height: 100%;
    transition: inherit;
    box-sizing: border-box;
    padding-top: max(0px, var(--safe-area-inset-top) - var(--vaadin-app-layout-navbar-offset-top));
    padding-bottom: max(0px, var(--safe-area-inset-bottom) - var(--vaadin-app-layout-navbar-offset-bottom));
    padding-inline: var(--safe-area-inset-inline-start) var(--safe-area-inset-inline-end);
  }

  :host([drawer-opened]:not([overlay])) [part~='content'] {
    padding-inline-start: 0;
  }

  @media (pointer: coarse) and (max-width: 800px) and (min-height: 500px) {
    :host {
      --vaadin-app-layout-touch-optimized: true;
    }
  }

  [part~='navbar'] {
    position: fixed;
    display: flex;
    align-items: center;
    top: 0;
    inset-inline: 0;
    transition: inherit;
    transition-property: inset-inline-start;
    padding-top: max(var(--vaadin-app-layout-navbar-padding-top, var(--vaadin-padding-s)), var(--safe-area-inset-top));
    padding-bottom: var(--vaadin-app-layout-navbar-padding-bottom, var(--vaadin-padding-s));
    padding-inline-start: max(
      var(--vaadin-app-layout-navbar-padding-inline-start, var(--vaadin-padding-s)),
      var(--safe-area-inset-left)
    );
    /* stylelint-disable-next-line declaration-block-no-redundant-longhand-properties */
    padding-inline-end: max(
      var(--vaadin-app-layout-navbar-padding-inline-end, var(--vaadin-padding-s)),
      var(--safe-area-inset-right)
    );
    z-index: 1;
    gap: var(--vaadin-app-layout-navbar-gap, var(--vaadin-gap-s));
    background: var(--vaadin-app-layout-navbar-background, var(--vaadin-background-container));
  }

  :host([primary-section='drawer'][drawer-opened]:not([overlay])) [part~='navbar'] {
    inset-inline-start: var(--vaadin-app-layout-drawer-offset-left, 0);
  }

  :host([primary-section='drawer']) [part='drawer'] {
    top: 0;
  }

  [part~='navbar-bottom'] {
    top: auto;
    bottom: 0;
    padding-top: var(--vaadin-app-layout-navbar-padding-top, var(--vaadin-padding-s));
    padding-bottom: max(
      var(--vaadin-app-layout-navbar-padding-bottom, var(--vaadin-padding-s)),
      var(--safe-area-inset-bottom)
    );
  }

  [part='drawer'] {
    overflow: auto;
    overscroll-behavior: contain;
    position: fixed;
    top: var(--vaadin-app-layout-navbar-offset-top, 0);
    bottom: var(--vaadin-app-layout-navbar-offset-bottom, var(--vaadin-viewport-offset-bottom, 0));
    inset-inline: var(--vaadin-app-layout-navbar-offset-left, 0) auto;
    transition: inherit;
    transition-property: transform, visibility;
    transform: translateX(calc(-100% - 20px));
    max-width: 90%;
    width: var(--_vaadin-app-layout-drawer-width);
    box-sizing: border-box;
    padding-block: var(--safe-area-inset-top) var(--safe-area-inset-bottom);
    padding-inline-start: var(--safe-area-inset-inline-start);
    outline: none;
    /* The drawer should be inaccessible by the tabbing navigation when it is closed. */
    visibility: hidden;
    display: flex;
    flex-direction: column;
    background: var(--vaadin-app-layout-drawer-background, transparent);
  }

  :host([has-navbar]:not([overlay])) [part='drawer'],
  :host([has-navbar]) [part='content'] {
    --safe-area-inset-top: 0px;
  }

  :host([drawer-opened]) [part='drawer'] {
    /* The drawer should be accessible by the tabbing navigation when it is opened. */
    visibility: visible;
    transform: translateX(0%);
    touch-action: manipulation;
  }

  [part='backdrop'] {
    background: var(--vaadin-overlay-backdrop-background, rgba(0, 0, 0, 0.2));
    forced-color-adjust: none;
  }

  :host(:not([drawer-opened])) [part='backdrop'] {
    opacity: 0 !important;
  }

  :host([overlay]) [part='backdrop'] {
    position: fixed;
    inset: 0;
    pointer-events: none;
    transition: opacity var(--vaadin-app-layout-transition-duration) linear;
    -webkit-tap-highlight-color: transparent;
  }

  :host([overlay]) [part='drawer'] {
    top: 0;
    bottom: 0;
    box-shadow: var(--vaadin-overlay-shadow, 0 8px 24px -4px rgba(0, 0, 0, 0.3));
    background: var(--vaadin-app-layout-drawer-background, var(--vaadin-background-color));
  }

  :host([overlay]) [part='drawer'],
  :host([overlay]) [part='backdrop'] {
    z-index: 2;
  }

  :host([drawer-opened][overlay]) [part='backdrop'] {
    pointer-events: auto;
    touch-action: manipulation;
  }

  :host([dir='rtl']) [part='drawer'] {
    transform: translateX(calc(100% + 20px));
  }

  :host([dir='rtl'][drawer-opened]) [part='drawer'] {
    transform: translateX(0%);
  }

  @media (max-width: 800px), (max-height: 600px) {
    :host {
      --vaadin-app-layout-drawer-overlay: true;
      --_vaadin-app-layout-drawer-width: var(--vaadin-app-layout-drawer-width, 320px);
    }
  }

  /* If a vaadin-scroller is used in the drawer, allow it to take all remaining space and contain scrolling */

  [part='drawer'] ::slotted(vaadin-scroller) {
    flex: 1;
    overscroll-behavior: contain;
  }

  @media (forced-colors: active) {
    :host([overlay]) [part='drawer'] {
      border: 3px solid;
    }
  }
`;var Mt=new WeakMap,ke=new WeakMap,ze={},Fi=0,ms=r=>r?.nodeType===Node.ELEMENT_NODE,Li=(...r)=>{console.error(`Error: ${r.join(" ")}. Skip setting aria-hidden.`)},Bn=(r,e)=>ms(r)?e.map(t=>{if(!ms(t))return Li(t,"is not a valid element"),null;let i=t;for(;i&&i!==r;){if(r.contains(i))return t;i=i.getRootNode().host}return Li(t,"is not contained inside",r),null}).filter(t=>!!t):(Li(r,"is not a valid element"),[]),Hn=(r,e,t,i)=>{let s=Bn(e,Array.isArray(r)?r:[r]);ze[t]||(ze[t]=new WeakMap);let o=ze[t],n=[],a=new Set,l=new Set(s),d=h=>{if(!h||a.has(h))return;a.add(h);let u=h.assignedSlot;u&&d(u),d(h.parentNode||h.host)};s.forEach(d);let c=h=>{if(!h||l.has(h))return;let u=h.shadowRoot;(u?[...h.children,...u.children]:[...h.children]).forEach(f=>{if(!["template","script","style"].includes(f.localName))if(a.has(f))c(f);else{let y=f.getAttribute(i),U=y!==null&&y!=="false",L=(Mt.get(f)||0)+1,T=(o.get(f)||0)+1;Mt.set(f,L),o.set(f,T),n.push(f),L===1&&U&&ke.set(f,!0),T===1&&f.setAttribute(t,"true"),U||f.setAttribute(i,"true")}})};return c(e),a.clear(),Fi+=1,()=>{n.forEach(h=>{let u=Mt.get(h)-1,p=o.get(h)-1;Mt.set(h,u),o.set(h,p),u||(ke.has(h)?ke.delete(h):h.removeAttribute(i)),p||h.removeAttribute(t)}),Fi-=1,Fi||(Mt=new WeakMap,Mt=new WeakMap,ke=new WeakMap,ze={})}},gs=(r,e=document.body,t="data-aria-hidden")=>{let i=Array.from(Array.isArray(r)?r:[r]);return e&&i.push(...Array.from(e.querySelectorAll("[aria-live]"))),Hn(i,e,t,"aria-hidden")};var nd="inert"in HTMLElement.prototype;var Pe=class{#t=null;constructor(e,t){this.host=e,this.callback=typeof t=="function"?t:()=>e}showModal(){let e=this.callback();this.#t=gs(e)}close(){this.#t&&(this.#t(),this.#t=null)}};var Bi=!1;window.addEventListener("keydown",()=>{Bi=!0},{capture:!0});window.addEventListener("mousedown",()=>{Bi=!1},{capture:!0});function nt(){return Bi}function vs(r){let e=r.style;if(e.visibility==="hidden"||e.display==="none")return!0;let t=window.getComputedStyle(r);return t.visibility==="hidden"||t.display==="none"}function Vn(r,e){let t=Math.max(r.tabIndex,0),i=Math.max(e.tabIndex,0);return t===0||i===0?i>t:t>i}function jn(r,e){let t=[];for(;r.length>0&&e.length>0;)Vn(r[0],e[0])?t.push(e.shift()):t.push(r.shift());return t.concat(r,e)}function Ni(r){let e=r.length;if(e<2)return r;let t=Math.ceil(e/2),i=Ni(r.slice(0,t)),s=Ni(r.slice(t));return jn(i,s)}function bs(r){return r.checkVisibility?!r.checkVisibility({visibilityProperty:!0}):r.offsetParent===null&&r.clientWidth===0&&r.clientHeight===0?!0:vs(r)}function Hi(r){return r.matches("input, select, textarea, button, object")?r.matches(":not([disabled])"):r.matches("a[href], area[href], iframe, [tabindex], [contentEditable]")}function kt(r){return r.getRootNode().activeElement===r}function Un(r){if(!Hi(r))return-1;let e=r.getAttribute("tabindex")||0;return Number(e)}function ys(r,e){if(r.nodeType!==Node.ELEMENT_NODE||vs(r))return!1;let t=r,i=Un(t),s=i>0;i>=0&&e.push(t);let o;return t.localName==="slot"?o=t.assignedNodes({flatten:!0}):o=(t.shadowRoot||t).children,[...o].forEach(n=>{s=ys(n,e)||s}),s}function xs(r){let e=[];return ys(r,e)?Ni(e):e}var Vi=[];var $e=class{trapNode=null;constructor(e){this.host=e}get#t(){return xs(this.trapNode)}get#e(){let e=this.#t;return e.indexOf(e.filter(kt).pop())}hostConnected(){document.addEventListener("keydown",this.#i)}hostDisconnected(){document.removeEventListener("keydown",this.#i)}trapFocus(e){if(this.trapNode=e,this.#t.length===0)throw this.trapNode=null,new Error("The trap node should have at least one focusable descendant or be focusable itself.");Vi.push(this),this.#e===-1&&this.#t[0].focus({focusVisible:nt()})}releaseFocus(){this.trapNode=null,Vi.pop()}#i=e=>{if(this.trapNode&&this===Array.from(Vi).pop()&&e.key==="Tab"){if(e.defaultPrevented)return;e.preventDefault();let t=e.shiftKey;this.#r(t)}};#r(e=!1){let t=this.#t,i=e?-1:1,s=this.#e,o=(t.length+s+i)%t.length,n=t[o];n.focus({focusVisible:!0}),n.localName==="input"&&n.select()}};var Wn=["__proto__","constructor","prototype"],Re=r=>{if(!r||typeof r!="object")return!1;let e=Object.getPrototypeOf(r);return e===Object.prototype||e===null};function Cs(r,e,t){return!Re(r)||!Re(e)||Object.keys(e).forEach(i=>{if(Wn.includes(i))return;let s=e[i];if(Re(s)){if(!Object.hasOwn(r,i)||!Re(r[i])){if(t&&Object.hasOwn(r,i)&&r[i])return;r[i]={}}Cs(r[i],s,t)}else t&&Array.isArray(s)?r[i]=[...s]:(!t||s!=null)&&(r[i]=s)}),r}function ji(r,...e){return e.forEach(t=>Cs(r,t,!0)),r}var zt=r=>class extends r{static get properties(){return{i18n:{type:Object},__effectiveI18n:{type:Object,sync:!0}}}static get defaultI18n(){return{}}constructor(){super(),this.i18n=ji({},this.constructor.defaultI18n)}get i18n(){return this.__customI18n}set i18n(t){t!==this.__customI18n&&(this.__customI18n=t,this.__effectiveI18n=ji({},this.constructor.defaultI18n,this.__customI18n))}};var qn={drawer:"Drawer"},ws=r=>class extends zt(r){static get properties(){return{primarySection:{type:String,value:"navbar",notify:!0,reflectToAttribute:!0,observer:"__primarySectionChanged",sync:!0},drawerOpened:{type:Boolean,notify:!0,value:!0,reflectToAttribute:!0,observer:"__drawerOpenedChanged",sync:!0},overlay:{type:Boolean,notify:!0,readOnly:!0,value:!1,reflectToAttribute:!0,observer:"__overlayChanged",sync:!0},closeDrawerOn:{type:String,value:"vaadin-router-location-changed",observer:"_closeDrawerOnChanged"}}}static get observers(){return["__i18nChanged(__effectiveI18n)"]}static get defaultI18n(){return qn}static dispatchCloseOverlayDrawerEvent(){window.dispatchEvent(new CustomEvent("close-overlay-drawer"))}get i18n(){return super.i18n}set i18n(t){super.i18n=t}constructor(){super(),this.__drawerToggleClickListener=this._drawerToggleClick.bind(this),this.__onDrawerKeyDown=this.__onDrawerKeyDown.bind(this),this.__closeOverlayDrawerListener=this.__closeOverlayDrawer.bind(this),this.__trapFocusInDrawer=this.__trapFocusInDrawer.bind(this),this.__releaseFocusFromDrawer=this.__releaseFocusFromDrawer.bind(this),this.__ariaModalController=new Pe(this,()=>[...this.querySelectorAll('vaadin-drawer-toggle, [slot="drawer"]')]),this.__focusTrapController=new $e(this)}connectedCallback(){super.connectedCallback(),this.__resizeObserver=new ResizeObserver(t=>this.__onResize(t)),this.__resizeObserver.observe(this),this.__resizeObserver.observe(this.$.drawer),this.__resizeObserver.observe(this.$.navbarTop),this.__resizeObserver.observe(this.$.navbarBottom),this.addEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.addEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.addEventListener("keydown",this.__onDrawerKeyDown)}ready(){super.ready(),this.addController(this.__focusTrapController),this.__setAriaExpanded(),this.__updateDrawerSize(),this._blockAnimationUntilAfterNextRender();let{overlayMode:t,touchOptimized:i}=this.__readCSSState();this.__setOverlayMode(t),this.__setTouchOptimized(i);let{drawerOffsetSize:s,navbarTopOffsetSize:o,navbarBottomOffsetSize:n}=this.__readCSSState();this.__setDrawerOffsetSize(s),this.__setNavbarTopOffsetSize(o),this.__setNavbarBottomOffsetSize(n),this.$.drawer.addEventListener("transitionstart",()=>{this.__isDrawerAnimating=!0}),this.$.drawer.addEventListener("transitionend",()=>{this.__isDrawerAnimating=!1,this.__scheduleResize(this.$.drawer)})}disconnectedCallback(){super.disconnectedCallback(),this.__resizeObserver.disconnect(),this.removeEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.removeEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.removeEventListener("keydown",this.__onDrawerKeyDown)}__onNavbarSlotChange(){let{touchOptimized:t}=this.__readCSSState();this.__setTouchOptimized(t),this.toggleAttribute("has-navbar",!!this.querySelector('[slot="navbar"]'));let{navbarTopOffsetSize:i,navbarBottomOffsetSize:s}=this.__readCSSState();this.__setNavbarTopOffsetSize(i),this.__setNavbarBottomOffsetSize(s)}__onDrawerSlotChange(){this.__updateDrawerSize(),this.toggleAttribute("has-drawer",!!this.querySelector('[slot="drawer"]'));let{drawerOffsetSize:t}=this.__readCSSState();this.__setDrawerOffsetSize(t)}__onResize(t){cancelAnimationFrame(this.__resizeRaf);let i=t.some(({target:h})=>h===this),s=t.some(({target:h})=>[this.$.navbarTop,this.$.navbarBottom].includes(h)),{overlayMode:o,touchOptimized:n,drawerOffsetSize:a,navbarTopOffsetSize:l,navbarBottomOffsetSize:d}=this.__readCSSState(),c=this.__isDrawerAnimating;this.__resizeRaf=requestAnimationFrame(()=>{i&&(this._blockAnimationUntilAfterNextRender(),this.__setOverlayMode(o)),(i||s)&&this.__setTouchOptimized(n),c||(this.__setDrawerOffsetSize(a),this.__setNavbarTopOffsetSize(l),this.__setNavbarBottomOffsetSize(d))})}__primarySectionChanged(t){["navbar","drawer"].includes(t)||(this.primarySection="navbar")}__drawerOpenedChanged(t,i){this.overlay&&(t?this.__trapFocusInDrawer():i&&this.__releaseFocusFromDrawer()),this.__setAriaExpanded()}__overlayChanged(t,i){i&&this.__restoreFocus()}__i18nChanged(){this.__updateDrawerAriaAttributes()}_drawerToggleClick(t){t.stopPropagation(),this.drawerOpened=!this.drawerOpened}__closeOverlayDrawer(){this.overlay&&(this.drawerOpened=!1)}__setAriaExpanded(){let t=this.querySelector("vaadin-drawer-toggle");t&&t.setAttribute("aria-expanded",this.drawerOpened)}__updateDrawerSize(){this.querySelectorAll("[slot=drawer]").length===0?(this.$.drawer.setAttribute("hidden",""),this.style.setProperty("--_vaadin-app-layout-drawer-width",0)):(this.$.drawer.removeAttribute("hidden"),this.style.removeProperty("--_vaadin-app-layout-drawer-width"))}__setDrawerOffsetSize(t){this.style.setProperty("--_vaadin-app-layout-drawer-offset-size",`${t}px`)}__setNavbarTopOffsetSize(t){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size",`${t}px`)}__setNavbarBottomOffsetSize(t){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size-bottom",`${t}px`)}__setOverlayMode(t){!this.overlay&&t&&(this._drawerStateSaved=this.drawerOpened,this.drawerOpened=!1),this._setOverlay(t),!this.overlay&&this._drawerStateSaved&&(this.drawerOpened=this._drawerStateSaved,this._drawerStateSaved=null),this.__updateDrawerAriaAttributes()}__updateDrawerAriaAttributes(){let t=this.$.drawer;this.overlay?(t.setAttribute("role","dialog"),t.setAttribute("aria-modal","true"),t.setAttribute("aria-label",this.__effectiveI18n.drawer)):(t.removeAttribute("role"),t.removeAttribute("aria-modal"),t.removeAttribute("aria-label"))}__drawerTransitionComplete(){return Promise.all(this.$.drawer.getAnimations().map(t=>t.finished))}async __trapFocusInDrawer(){await this.__drawerTransitionComplete(),this.drawerOpened&&(this.$.drawer.setAttribute("tabindex","0"),this.__ariaModalController.showModal(),this.__focusTrapController.trapFocus(this.$.drawer))}async __releaseFocusFromDrawer(){if(await this.__drawerTransitionComplete(),this.drawerOpened)return;this.__restoreFocus();let t=this.querySelector("vaadin-drawer-toggle");t&&t.focus({focusVisible:nt()})}__restoreFocus(){this.__ariaModalController.close(),this.__focusTrapController.releaseFocus(),this.$.drawer.removeAttribute("tabindex")}__onDrawerKeyDown(t){t.key==="Escape"&&this.overlay&&(this.drawerOpened=!1)}_closeDrawerOnChanged(t,i){i&&window.removeEventListener(i,this.__closeOverlayDrawerListener),t&&window.addEventListener(t,this.__closeOverlayDrawerListener)}_onBackdropClick(t){t.currentTarget.style.removeProperty("pointer-events"),this._close()}_onBackdropTouchend(t){if(t.preventDefault(),navigator.standalone){let i=t.currentTarget;i.style.pointerEvents="auto",setTimeout(()=>i.style.removeProperty("pointer-events"),400)}this._close()}_close(){this.drawerOpened=!1}_getCustomPropertyValue(t){return(getComputedStyle(this).getPropertyValue(t)||"").trim().toLowerCase()}__setTouchOptimized(t){let i=this.querySelectorAll('[slot*="navbar"]');i.length>0&&Array.from(i).forEach(n=>{n.getAttribute("slot").indexOf("touch-optimized")>-1&&(n.__touchOptimized=!0),t&&n.__touchOptimized?n.setAttribute("slot","navbar-bottom"):n.setAttribute("slot","navbar")});let s=this.$.navbarTop.querySelector("[name=navbar]").assignedNodes().length>0;this.$.navbarTop.toggleAttribute("hidden",!s);let o=this.$.navbarBottom.querySelector("[name=navbar-bottom]").assignedNodes().length>0;this.$.navbarBottom.toggleAttribute("hidden",!o)}_blockAnimationUntilAfterNextRender(){this.setAttribute("no-anim",""),this.__debounceAnimation=m.debounce(this.__debounceAnimation,N,()=>{setTimeout(()=>{this.removeAttribute("no-anim")})})}__scheduleResize(t){this.__resizeObserver.unobserve(t),this.__resizeObserver.observe(t)}__readCSSState(){return{overlayMode:this._getCustomPropertyValue("--vaadin-app-layout-drawer-overlay")==="true",touchOptimized:this._getCustomPropertyValue("--vaadin-app-layout-touch-optimized")==="true",drawerOffsetSize:this.$.drawer.getBoundingClientRect().width,navbarTopOffsetSize:this.$.navbarTop.getBoundingClientRect().height,navbarBottomOffsetSize:this.$.navbarBottom.getBoundingClientRect().height}}};var Ui=class extends ws(z(S(C(w(b))))){static get is(){return"vaadin-app-layout"}static get styles(){return _s}render(){return g`
      <div part="navbar navbar-top" id="navbarTop">
        <slot name="navbar" @slotchange="${this.__onNavbarSlotChange}"></slot>
      </div>
      <div part="backdrop" @click="${this._onBackdropClick}" @touchend="${this._onBackdropTouchend}"></div>
      <div part="drawer" id="drawer">
        <slot name="drawer" id="drawerSlot" @slotchange="${this.__onDrawerSlotChange}"></slot>
      </div>
      <div part="content">
        <slot></slot>
      </div>
      <div part="navbar navbar-bottom" id="navbarBottom" hidden>
        <slot name="navbar-bottom"></slot>
      </div>
      <div hidden>
        <slot id="touchSlot" name="navbar touch-optimized" @slotchange="${this.__onNavbarSlotChange}"></slot>
      </div>
    `}};x(Ui);var Oe=_`
  :host {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    text-align: center;
    gap: var(--vaadin-button-gap, 0 var(--vaadin-gap-s));
    white-space: var(--vaadin-button-label-wrap, normal);
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
    cursor: var(--vaadin-clickable-cursor);
    box-sizing: border-box;
    flex-shrink: 0;
    height: var(--vaadin-button-height, fit-content);
    margin: var(--vaadin-button-margin, 0);
    padding: var(--vaadin-button-padding, var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container));
    font-family: var(--vaadin-button-font-family, inherit);
    font-size: var(--vaadin-button-font-size, inherit);
    line-height: var(--vaadin-button-line-height, inherit);
    font-weight: var(--vaadin-button-font-weight, 500);
    color: var(--vaadin-button-text-color, var(--vaadin-text-color));
    background: var(--vaadin-button-background, var(--vaadin-background-container));
    background-origin: border-box;
    border: var(--vaadin-button-border-width, 1px) solid
      var(--vaadin-button-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--vaadin-button-border-radius, var(--vaadin-radius-m));
    touch-action: manipulation;
  }

  :host([hidden]) {
    display: none !important;
  }

  .vaadin-button-container,
  [part='prefix'],
  [part='suffix'] {
    display: contents;
  }

  [part='label'] {
    overflow: hidden;
    text-overflow: ellipsis;
  }

  :host(:is([focus-ring], :focus-visible)) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: 1px;
  }

  :host([theme~='primary']) {
    --vaadin-button-background: var(--vaadin-text-color);
    --vaadin-button-text-color: var(--vaadin-background-color);
    --vaadin-button-border-color: transparent;
  }

  :host([theme~='tertiary']) {
    background: transparent;
    border-color: transparent;
  }

  :host([disabled]) {
    pointer-events: var(--_vaadin-button-disabled-pointer-events, none);
    cursor: var(--vaadin-disabled-cursor);
    opacity: 0.5;
  }

  :host([disabled][theme~='primary']) {
    --vaadin-button-text-color: var(--vaadin-background-container-strong);
    --vaadin-button-background: var(--vaadin-text-color-disabled);
  }

  @media (forced-colors: active) {
    :host {
      --vaadin-button-border-width: 1px;
      --vaadin-button-background: ButtonFace;
      --vaadin-button-text-color: ButtonText;
    }

    :host([theme~='primary']) {
      forced-color-adjust: none;
      --vaadin-button-background: CanvasText;
      --vaadin-button-text-color: Canvas;
      --vaadin-icon-color: Canvas;
    }

    ::slotted(*) {
      forced-color-adjust: auto;
    }

    :host([disabled]) {
      --vaadin-button-background: transparent !important;
      --vaadin-button-border-color: GrayText !important;
      --vaadin-button-text-color: GrayText !important;
      opacity: 1;
    }
  }
`;var Gn=!1,Kn=r=>r,Xi=typeof document.head.style.touchAction=="string",Gi="__polymerGestures",Wi="__polymerGesturesHandled",Ki="__polymerGesturesTouchAction",Ss=25,Es=5,Xn=2,Yn=["mousedown","mousemove","mouseup","click"],Zn=[0,1,4,2],Qn=(function(){try{return new MouseEvent("test",{buttons:1}).buttons===1}catch{return!1}})();function Yi(r){return Yn.indexOf(r)>-1}var Is=!1;(function(){try{let r=Object.defineProperty({},"passive",{get(){Is=!0}});window.addEventListener("test",null,r),window.removeEventListener("test",null,r)}catch{}})();function Jn(r){if(!(Yi(r)||r==="touchend")&&Xi&&Is&&Gn)return{passive:!0}}var ta=navigator.userAgent.match(/iP(?:[oa]d|hone)|Android/u),ea={button:!0,command:!0,fieldset:!0,input:!0,keygen:!0,optgroup:!0,option:!0,select:!0,textarea:!0};function xt(r){let e=r.type;if(!Yi(e))return!1;if(e==="mousemove"){let i=r.buttons??1;return r instanceof window.MouseEvent&&!Qn&&(i=Zn[r.which]||0),!!(i&1)}return(r.button??0)===0}function ia(r){if(r.type==="click"){if(r.detail===0)return!0;let e=at(r);if(!e.nodeType||e.nodeType!==Node.ELEMENT_NODE)return!0;let t=e.getBoundingClientRect(),i=r.pageX,s=r.pageY;return!(i>=t.left&&i<=t.right&&s>=t.top&&s<=t.bottom)}return!1}var J={mouse:{target:null,mouseIgnoreJob:null},touch:{x:0,y:0,id:-1,scrollDecided:!1}};function ra(r){let e="auto",t=ks(r);for(let i=0,s;i<t.length;i++)if(s=t[i],s[Ki]){e=s[Ki];break}return e}function Ms(r,e,t){r.movefn=e,r.upfn=t,document.addEventListener("mousemove",e),document.addEventListener("mouseup",t)}function Pt(r){document.removeEventListener("mousemove",r.movefn),document.removeEventListener("mouseup",r.upfn),r.movefn=null,r.upfn=null}var ks=window.ShadyDOM&&window.ShadyDOM.noPatch?window.ShadyDOM.composedPath:r=>r.composedPath&&r.composedPath()||[],Zi={},yt=[];function sa(r,e){let t=document.elementFromPoint(r,e),i=t;for(;i?.shadowRoot&&!window.ShadyDOM;){let s=i;if(i=i.shadowRoot.elementFromPoint(r,e),s===i)break;i&&(t=i)}return t}function at(r){let e=ks(r);return e.length>0?e[0]:r.target}function oa(r){let e=r.type,i=r.currentTarget[Gi];if(!i)return;let s=i[e];if(!s)return;if(!r[Wi]&&(r[Wi]={},e.startsWith("touch"))){let n=r.changedTouches[0];if(e==="touchstart"&&r.touches.length===1&&(J.touch.id=n.identifier),J.touch.id!==n.identifier)return;Xi||(e==="touchstart"||e==="touchmove")&&na(r)}let o=r[Wi];if(!o.skip){for(let n=0,a;n<yt.length;n++)a=yt[n],s[a.name]&&!o[a.name]&&a.flow&&a.flow.start.indexOf(r.type)>-1&&a.reset&&a.reset();for(let n=0,a;n<yt.length;n++)a=yt[n],s[a.name]&&!o[a.name]&&(o[a.name]=!0,a[e](r))}}function na(r){let e=r.changedTouches[0],t=r.type;if(t==="touchstart")J.touch.x=e.clientX,J.touch.y=e.clientY,J.touch.scrollDecided=!1;else if(t==="touchmove"){if(J.touch.scrollDecided)return;J.touch.scrollDecided=!0;let i=ra(r),s=!1,o=Math.abs(J.touch.x-e.clientX),n=Math.abs(J.touch.y-e.clientY);r.cancelable&&(i==="none"?s=!0:i==="pan-x"?s=n>o:i==="pan-y"&&(s=o>n)),s?r.preventDefault():De("track")}}function Ct(r,e,t){return Zi[e]?(aa(r,e,t),!0):!1}function aa(r,e,t){let i=Zi[e],s=i.deps,o=i.name,n=r[Gi];n||(r[Gi]=n={});for(let a=0,l,d;a<s.length;a++)l=s[a],!(ta&&Yi(l)&&l!=="click")&&(d=n[l],d||(n[l]=d={_count:0}),d._count===0&&r.addEventListener(l,oa,Jn(l)),d[o]=(d[o]||0)+1,d._count=(d._count||0)+1);r.addEventListener(e,t),i.touchAction&&Fe(r,i.touchAction)}function Qi(r){yt.push(r),r.emits.forEach(e=>{Zi[e]=r})}function la(r){for(let e=0,t;e<yt.length;e++){t=yt[e];for(let i=0,s;i<t.emits.length;i++)if(s=t.emits[i],s===r)return t}return null}function Fe(r,e){Xi&&r instanceof HTMLElement&&k.run(()=>{r.style.touchAction=e}),r[Ki]=e}function Ji(r,e,t){let i=new Event(e,{bubbles:!0,cancelable:!0,composed:!0});if(i.detail=t,Kn(r).dispatchEvent(i),i.defaultPrevented){let s=t.preventer||t.sourceEvent;s?.preventDefault&&s.preventDefault()}}function De(r){let e=la(r);e.info&&(e.info.prevent=!0)}Qi({name:"downup",deps:["mousedown","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["down","up"],info:{movefn:null,upfn:null},reset(){Pt(this.info)},mousedown(r){if(!xt(r))return;let e=at(r),t=this,i=o=>{xt(o)||(Zt("up",e,o),Pt(t.info))},s=o=>{xt(o)&&Zt("up",e,o),Pt(t.info)};Ms(this.info,i,s),Zt("down",e,r)},touchstart(r){Zt("down",at(r),r.changedTouches[0],r)},touchend(r){Zt("up",at(r),r.changedTouches[0],r)}});function Zt(r,e,t,i){e&&Ji(e,r,{x:t.clientX,y:t.clientY,sourceEvent:t,preventer:i,prevent(s){return De(s)}})}Qi({name:"track",touchAction:"none",deps:["mousedown","touchstart","touchmove","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["track"],info:{x:0,y:0,state:"start",started:!1,moves:[],addMove(r){this.moves.length>Xn&&this.moves.shift(),this.moves.push(r)},movefn:null,upfn:null,prevent:!1},reset(){this.info.state="start",this.info.started=!1,this.info.moves=[],this.info.x=0,this.info.y=0,this.info.prevent=!1,Pt(this.info)},mousedown(r){if(!xt(r))return;let e=at(r),t=this,i=o=>{let n=o.clientX,a=o.clientY;As(t.info,n,a)&&(t.info.state=t.info.started?o.type==="mouseup"?"end":"track":"start",t.info.state==="start"&&De("tap"),t.info.addMove({x:n,y:a}),xt(o)||(t.info.state="end",Pt(t.info)),e&&qi(t.info,e,o),t.info.started=!0)},s=o=>{t.info.started&&i(o),Pt(t.info)};Ms(this.info,i,s),this.info.x=r.clientX,this.info.y=r.clientY},touchstart(r){let e=r.changedTouches[0];this.info.x=e.clientX,this.info.y=e.clientY},touchmove(r){let e=at(r),t=r.changedTouches[0],i=t.clientX,s=t.clientY;As(this.info,i,s)&&(this.info.state==="start"&&De("tap"),this.info.addMove({x:i,y:s}),qi(this.info,e,t),this.info.state="track",this.info.started=!0)},touchend(r){let e=at(r),t=r.changedTouches[0];this.info.started&&(this.info.state="end",this.info.addMove({x:t.clientX,y:t.clientY}),qi(this.info,e,t))}});function As(r,e,t){if(r.prevent)return!1;if(r.started)return!0;let i=Math.abs(r.x-e),s=Math.abs(r.y-t);return i>=Es||s>=Es}function qi(r,e,t){if(!e)return;let i=r.moves[r.moves.length-2],s=r.moves[r.moves.length-1],o=s.x-r.x,n=s.y-r.y,a,l=0;i&&(a=s.x-i.x,l=s.y-i.y),Ji(e,"track",{state:r.state,x:t.clientX,y:t.clientY,dx:o,dy:n,ddx:a,ddy:l,sourceEvent:t,hover(){return sa(t.clientX,t.clientY)}})}Qi({name:"tap",deps:["mousedown","click","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["click","touchend"]},emits:["tap"],info:{x:NaN,y:NaN,prevent:!1},reset(){this.info.x=NaN,this.info.y=NaN,this.info.prevent=!1},mousedown(r){xt(r)&&(this.info.x=r.clientX,this.info.y=r.clientY)},click(r){xt(r)&&Ts(this.info,r)},touchstart(r){let e=r.changedTouches[0];this.info.x=e.clientX,this.info.y=e.clientY},touchend(r){Ts(this.info,r.changedTouches[0],r)}});function Ts(r,e,t){let i=Math.abs(e.clientX-r.x),s=Math.abs(e.clientY-r.y),o=at(t||e);!o||ea[o.localName]&&o.hasAttribute("disabled")||(isNaN(i)||isNaN(s)||i<=Ss&&s<=Ss||ia(e))&&(r.prevent||Ji(o,"tap",{x:e.clientX,y:e.clientY,sourceEvent:e,preventer:t}))}function tr(r,e){return e?e.closest?.(r)||tr(r,e.getRootNode().host):null}function er(r){return new Set(r?r.split(" ").filter(Boolean):[])}function zs(r){return r?[...r].join(" "):""}function A(r,e,t){t?r.setAttribute(e,t):r.removeAttribute(e)}function Ps(r){return er(Array.isArray(r)?r.join(" "):r)}function ir(r,e,t){t=Ps(t);let i=er(r.getAttribute(e));t.forEach(s=>i.add(s)),A(r,e,zs(i))}function rr(r,e,t){t=Ps(t);let i=er(r.getAttribute(e));t.forEach(s=>i.delete(s)),A(r,e,zs(i))}function $t(r){return r.nodeType===Node.TEXT_NODE&&r.textContent.trim()===""}function $s(r){return r?!!(r.nodeType===Node.ELEMENT_NODE&&(customElements.get(r.localName)||r.children.length>0)||r.textContent?.trim()):!1}var da=r=>class extends r{static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}_disabledChanged(t){this._setAriaDisabled(t)}_setAriaDisabled(t){A(this,"aria-disabled",t)}click(){this.disabled||super.click()}},Rt=E(da);var ha=r=>class extends r{ready(){super.ready(),this.addEventListener("keydown",t=>{this._onKeyDown(t)}),this.addEventListener("keyup",t=>{this._onKeyUp(t)})}_onKeyDown(t){switch(t.key){case"Enter":this._onEnter(t);break;case"Escape":this._onEscape(t);break;default:break}}_onKeyUp(t){}_onEnter(t){}_onEscape(t){}},Ot=E(ha);var Rs=r=>class extends Rt(Ot(r)){get _activeKeys(){return[" "]}ready(){super.ready(),Ct(this,"down",t=>{this._shouldSetActive(t)&&this._setActive(!0)}),Ct(this,"up",()=>{this._setActive(!1)})}disconnectedCallback(){super.disconnectedCallback(),this._setActive(!1)}_shouldSetActive(t){return!this.disabled}_onKeyDown(t){super._onKeyDown(t),this._shouldSetActive(t)&&this._activeKeys.includes(t.key)&&(this._setActive(!0),document.addEventListener("keyup",i=>{this._activeKeys.includes(i.key)&&this._setActive(!1)},{once:!0}))}_setActive(t){this.toggleAttribute("active",t)}};var ca=r=>class extends r{get _keyboardActive(){return nt()}ready(){this.addEventListener("focusin",t=>{this._shouldSetFocus(t)&&this._setFocused(!0)}),this.addEventListener("focusout",t=>{this._shouldRemoveFocus(t)&&this._setFocused(!1)}),super.ready()}disconnectedCallback(){super.disconnectedCallback(),this.hasAttribute("focused")&&this._setFocused(!1)}focus(t){super.focus(t),t?.focusVisible!==!1&&this.setAttribute("focus-ring","")}_setFocused(t){this.toggleAttribute("focused",t),this.toggleAttribute("focus-ring",t&&this._keyboardActive)}_shouldSetFocus(t){return!0}_shouldRemoveFocus(t){return!0}},Dt=E(ca);var Ft=r=>class extends Rt(r){static get properties(){return{tabindex:{type:Number,reflectToAttribute:!0,observer:"_tabindexChanged",sync:!0},_lastTabIndex:{type:Number}}}_disabledChanged(t,i){super._disabledChanged(t,i),!this.__shouldAllowFocusWhenDisabled()&&(t?(this.tabindex!==void 0&&(this._lastTabIndex=this.tabindex),this.setAttribute("tabindex","-1")):i&&(this._lastTabIndex!==void 0?this.setAttribute("tabindex",this._lastTabIndex):this.tabindex=void 0))}_tabindexChanged(t){this.__shouldAllowFocusWhenDisabled()||this.disabled&&t!==-1&&(this._lastTabIndex=t,this.setAttribute("tabindex","-1"))}focus(t){(!this.disabled||this.__shouldAllowFocusWhenDisabled())&&super.focus(t)}__shouldAllowFocusWhenDisabled(){return!1}};var ua=["mousedown","mouseup","click","dblclick","keypress","keydown","keyup"],Lt=r=>class extends Rs(Ft(Dt(r))){constructor(){super(),this.__onInteractionEvent=this.__onInteractionEvent.bind(this),ua.forEach(t=>{this.addEventListener(t,this.__onInteractionEvent,!0)}),this.tabindex=0}get _activeKeys(){return["Enter"," "]}ready(){super.ready(),this.hasAttribute("role")||this.setAttribute("role","button"),this.__shouldAllowFocusWhenDisabled()&&this.style.setProperty("--_vaadin-button-disabled-pointer-events","auto")}_onKeyDown(t){super._onKeyDown(t),!(t.altKey||t.shiftKey||t.ctrlKey||t.metaKey)&&this._activeKeys.includes(t.key)&&(t.preventDefault(),this.click())}__onInteractionEvent(t){this.__shouldSuppressInteractionEvent(t)&&t.stopImmediatePropagation()}__shouldSuppressInteractionEvent(t){return this.disabled}};var Os=_`
  [part='icon'] {
    background: currentColor;
    display: block;
    height: var(--vaadin-icon-size, 1lh);
    mask: var(--_vaadin-icon-menu) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    width: var(--vaadin-icon-size, 1lh);
  }

  [hidden] {
    display: none !important;
  }

  @media (forced-colors: active) {
    [part='icon'] {
      background: CanvasText;
    }
  }
`;var sr=class extends Lt(q(S(C(w(b))))){static get is(){return"vaadin-drawer-toggle"}static get styles(){return[Oe,Os]}static get properties(){return{ariaLabel:{type:String,value:"Toggle navigation panel",reflectToAttribute:!0,sync:!0},_showFallbackIcon:{type:Boolean,value:!1}}}constructor(){super(),this.addEventListener("click",()=>{this.dispatchEvent(new CustomEvent("drawer-toggle-click",{bubbles:!0,composed:!0}))})}render(){return g`
      <slot id="slot" @slotchange="${this._toggleFallbackIcon}">
        <div part="icon"></div>
      </slot>
      <div part="icon" ?hidden="${!this._showFallbackIcon}"></div>
    `}ready(){super.ready(),this._toggleFallbackIcon()}_toggleFallbackIcon(){let e=this.$.slot.assignedNodes();this._showFallbackIcon=e.length>0&&e.every(t=>$t(t))}};x(sr);var H={ATTRIBUTE:1,CHILD:2,PROPERTY:3,BOOLEAN_ATTRIBUTE:4,EVENT:5,ELEMENT:6},$=r=>(...e)=>({_$litDirective$:r,values:e}),R=class{constructor(e){}get _$AU(){return this._$AM._$AU}_$AT(e,t,i){this._$Ct=e,this._$AM=t,this._$Ci=i}_$AS(e,t){return this.update(e,t)}update(e,t){return this.render(...t)}};var tt=$(class extends R{constructor(r){if(super(r),r.type!==H.ATTRIBUTE||r.name!=="class"||r.strings?.length>2)throw Error("`classMap()` can only be used in the `class` attribute and must be the only part in the attribute.")}render(r){return" "+Object.keys(r).filter(e=>r[e]).join(" ")+" "}update(r,[e]){if(this.st===void 0){this.st=new Set,r.strings!==void 0&&(this.nt=new Set(r.strings.join(" ").split(/\s/).filter(i=>i!=="")));for(let i in e)e[i]&&!this.nt?.has(i)&&this.st.add(i);return this.render(e)}let t=r.element.classList;for(let i of this.st)i in e||(t.remove(i),this.st.delete(i));for(let i in e){let s=!!e[i];s===this.st.has(i)||this.nt?.has(i)||(s?(t.add(i),this.st.add(i)):(t.remove(i),this.st.delete(i)))}return P}});var Nt=_`
  .sr-only {
    border: 0 !important;
    clip: rect(1px, 1px, 1px, 1px) !important;
    clip-path: inset(50%) !important;
    height: 1px !important;
    margin: -1px !important;
    overflow: hidden !important;
    padding: 0 !important;
    position: absolute !important;
    width: 1px !important;
    white-space: nowrap !important;
  }
`;var et=class{constructor(e,t,i={}){this.target=e,this.callback=t,this.forceInitial=i.forceInitial,this._storedNodes=[],this._isSlot=e instanceof HTMLSlotElement,this._connected=!1,this._scheduled=!1,this._boundSchedule=()=>{this._schedule()},this.connect(),i.syncInitial?this.flush():this._schedule()}connect(){this.target.addEventListener("slotchange",this._boundSchedule),this._connected=!0}disconnect(){this.target.removeEventListener("slotchange",this._boundSchedule),this._connected=!1}_schedule(){this._scheduled||(this._scheduled=!0,queueMicrotask(()=>{this._scheduled&&this.flush()}))}flush(){this._connected&&(this._scheduled=!1,this._processNodes())}_collectNodes(){let e=this._isSlot?[this.target]:[...this.target.querySelectorAll("slot")];return[...new Set(e.flatMap(t=>t.assignedNodes({flatten:!0})))]}_groupNodesBySlot(e){let t=new Map;return e.forEach(i=>{let s=i.assignedSlot;t.set(s,t.get(s)??[]),t.get(s).push(i)}),t}_collectMovedNodes(e){let t=this._groupNodesBySlot(e),i=this._groupNodesBySlot(this._storedNodes),s=[];return t.forEach((o,n)=>{let a=i.get(n)||[];new Set(a).difference(new Set(o)).size>0||a.forEach((l,d)=>{o.indexOf(l)!==d&&s.push(l)})}),s}_processNodes(){let e=this._collectNodes(),t=e.filter(o=>!this._storedNodes.includes(o)),i=this._storedNodes.filter(o=>!e.includes(o)),s=this._collectMovedNodes(e);(t.length||i.length||s.length||this.forceInitial)&&this.callback({addedNodes:t,currentNodes:e,movedNodes:s,removedNodes:i}),this.forceInitial&&(this.forceInitial=!1),this._storedNodes=e}};var Ds=_`
  :host {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    vertical-align: baseline;
    box-sizing: border-box;
    --_border-width: var(--vaadin-badge-border-width, 1px);
    gap: var(--vaadin-badge-gap, 0.25em);
    padding: var(--vaadin-badge-padding, 0 calc(0.5lh - 0.25em));
    font-size: var(--vaadin-badge-font-size, 0.875rem);
    font-family: var(--vaadin-badge-font-family, inherit);
    font-weight: var(--vaadin-badge-font-weight, 500);
    line-height: var(--vaadin-badge-line-height, 1lh);
    color: var(--vaadin-badge-text-color, var(--vaadin-text-color));
    background: var(--vaadin-badge-background, transparent);
    border: var(--_border-width) solid var(--vaadin-badge-border-color, var(--vaadin-border-color));
    border-radius: var(--vaadin-badge-border-radius, 100vh);
    min-width: calc(1lh + var(--_border-width) * 2);
    white-space: nowrap;
    --vaadin-icon-size: 1em;
    /* prevent from stretching */
    height: round(1lh + var(--_border-width) * 2, 0.125rem);
    flex: none;
    /* Only reserve 1lh of space (treat border as an outline) */
    margin: calc(var(--_border-width) * -1);
  }

  :host([hidden]) {
    display: none !important;
  }

  [part='content'] {
    overflow: hidden;
    text-overflow: ellipsis;
  }

  :host(:not([has-icon])) [part='icon'],
  :host(:not([has-content])) [part='content'],
  :host(:not([has-number])) [part='number'] {
    display: none;
  }

  :host(:is([theme~='filled'], [theme~='dot'])) {
    background: var(--vaadin-text-color);
    color: var(--vaadin-background-color);
  }

  :host([theme~='icon-only']),
  :host([has-icon]:not([has-content], [has-number])) {
    padding: 0;
  }

  :host([theme~='icon-only']),
  :host([theme~='number-only']) {
    gap: 0;
  }

  :host([theme~='dot']) {
    min-width: 0;
    width: round(0.5em, 0.125rem);
    height: round(0.5em, 0.125rem);
    padding: 0;
    margin: 0;
  }

  @media (forced-colors: active) {
    :host {
      --_border-width: 1px !important;
      border: var(--_border-width) solid !important;
    }
  }
`;var or=class extends z(S(C(w(b)))){static get is(){return"vaadin-badge"}static get styles(){return[Ds,Nt]}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{number:{type:Number}}}render(){let e=(this._theme||"").split(" "),t=e.includes("icon-only"),i=e.includes("number-only"),s=e.includes("dot");return g`
      <div part="icon" class="${tt({"sr-only":i||s})}">
        <slot name="icon"></slot>
      </div>
      <div part="number" class="${tt({"sr-only":t||s})}">${this.number}</div>
      <div part="content" class="${tt({"sr-only":i||t||s})}">
        <slot></slot>
      </div>
    `}willUpdate(e){super.willUpdate(e),e.has("number")&&this.toggleAttribute("has-number",this.number!=null)}firstUpdated(){super.firstUpdated(),this.__contentSlot=this.shadowRoot.querySelector("slot:not([name])"),this.__slotObserver=new et(this.__contentSlot,()=>{this.__updateHasContent()},{syncInitial:!0});let e=this.shadowRoot.querySelector('slot[name="icon"]');this.__iconSlotObserver=new et(e,({currentNodes:t})=>{this.toggleAttribute("has-icon",t.length>0)},{syncInitial:!0}),this.__textObserver=new MutationObserver(()=>{this.__updateHasContent()}),this.__textObserver.observe(this,{characterData:!0,subtree:!0})}__updateHasContent(){let e=this.__contentSlot.assignedNodes({flatten:!0});this.toggleAttribute("has-content",e.some(t=>!$t(t)))}};x(or);var pa=0;function Bt(){return pa++}var G=class extends EventTarget{static generateId(e,t="default"){return`${t}-${e.localName}-${Bt()}`}constructor(e,t,i,s={}){super();let{initializer:o,multiple:n,observe:a,useUniqueId:l,uniqueIdPrefix:d}=s;this.host=e,this.slotName=t,this.tagName=i,this.observe=typeof a=="boolean"?a:!0,this.multiple=typeof n=="boolean"?n:!1,this.slotInitializer=o,n&&(this.nodes=[]),l&&(this.defaultId=this.constructor.generateId(e,d||t))}hostConnected(){this.initialized||(this.multiple?this.initMultiple():this.initSingle(),this.observe&&this.observeSlot(),this.initialized=!0)}initSingle(){let e=this.getSlotChild();e?(this.node=e,this.initAddedNode(e)):(e=this.attachDefaultNode(),this.initNode(e))}initMultiple(){let e=this.getSlotChildren();if(e.length===0){let t=this.attachDefaultNode();t&&(this.nodes=[t],this.initNode(t))}else this.nodes=e,e.forEach(t=>{this.initAddedNode(t)})}attachDefaultNode(){let{host:e,slotName:t,tagName:i}=this,s=this.defaultNode;return!s&&i&&(s=document.createElement(i),s instanceof Element&&(t!==""&&s.setAttribute("slot",t),this.defaultNode=s)),s&&(this.node=s,e.appendChild(s)),s}getSlotChildren(){let{slotName:e}=this;return Array.from(this.host.childNodes).filter(t=>t.nodeType===Node.ELEMENT_NODE&&t.hasAttribute("data-slot-ignore")?!1:t.nodeType===Node.ELEMENT_NODE&&t.slot===e||t.nodeType===Node.TEXT_NODE&&t.textContent.trim()&&e==="")}getSlotChild(){return this.getSlotChildren()[0]}initNode(e){let{slotInitializer:t}=this;t&&t(e,this.host)}initCustomNode(e){}teardownNode(e){}initAddedNode(e){e!==this.defaultNode&&(this.initCustomNode(e),this.initNode(e))}observeSlot(){let{slotName:e}=this,t=e===""?"slot:not([name])":`slot[name=${e}]`,i=this.host.shadowRoot.querySelector(t);new et(i,({addedNodes:s,removedNodes:o})=>{let n=this.multiple?this.nodes:[this.node],a=s.filter(l=>!$t(l)&&!n.includes(l)&&!(l.nodeType===Node.ELEMENT_NODE&&l.hasAttribute("data-slot-ignore")));o.length&&(this.multiple?this.nodes=n.filter(l=>!o.includes(l)):o.includes(this.node)&&(this.node=null),o.forEach(l=>{this.teardownNode(l)})),a?.length>0&&(this.multiple?(this.defaultNode&&this.defaultNode.remove(),this.nodes=[...n,...a].filter(l=>l!==this.defaultNode),a.forEach(l=>{this.initAddedNode(l)})):(this.node&&this.node.remove(),this.node=a[0],this.initAddedNode(this.node)))})}};var F=class extends G{constructor(e){super(e,"tooltip"),this.setTarget(e)}initCustomNode(e){e.target=this.target,this.ariaTarget!==void 0&&(e.ariaTarget=this.ariaTarget),this.context!==void 0&&(e.context=this.context),this.manual!==void 0&&(e.manual=this.manual),this.position!==void 0&&(e._position=this.position),this.shouldShow!==void 0&&(e.shouldShow=this.shouldShow),this.manual||this.host.setAttribute("has-tooltip",""),this.#e(e),e.addEventListener("content-changed",this.#t)}teardownNode(e){this.manual||this.host.removeAttribute("has-tooltip"),e.removeEventListener("content-changed",this.#t),this.#e(null)}setAriaTarget(e){this.ariaTarget=e;let t=this.node;t&&(t.ariaTarget=e)}setContext(e){this.context=e;let t=this.node;t&&(t.context=e)}setManual(e){this.manual=e;let t=this.node;t&&(t.manual=e)}setPosition(e){this.position=e;let t=this.node;t&&(t._position=e)}setShouldShow(e){this.shouldShow=e;let t=this.node;t&&(t.shouldShow=e)}setTarget(e){this.target=e;let t=this.node;t&&(t.target=e)}open(e){let t=this.node;t?.isConnected&&t._stateController.open(e)}close(e){let t=this.node;t&&t._stateController.close(e)}#t=e=>{this.#e(e.target)};#e(e){this.dispatchEvent(new CustomEvent("tooltip-changed",{detail:{node:e}}))}};var nr=class extends Lt(z(S(C(w(b))))){static get is(){return"vaadin-button"}static get styles(){return Oe}static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}render(){return g`
      <div class="vaadin-button-container" role="presentation">
        <span part="prefix" aria-hidden="true">
          <slot name="prefix"></slot>
        </span>
        <span part="label">
          <slot></slot>
        </span>
        <span part="suffix" aria-hidden="true">
          <slot name="suffix"></slot>
        </span>

        <slot name="tooltip"></slot>
      </div>
    `}ready(){super.ready(),this._tooltipController=new F(this),this.addController(this._tooltipController)}__shouldAllowFocusWhenDisabled(){return window.Vaadin.featureFlags.accessibleDisabledButtons}};x(nr);var Fs=(r="vaadin-details-summary")=>_`
  :host {
    align-items: center;
    background: var(--${O(r)}-background, transparent);
    background-origin: border-box;
    border: var(--${O(r)}-border-width, 0) solid
      var(--${O(r)}-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--${O(r)}-border-radius, var(--vaadin-radius-m));
    box-sizing: border-box;
    color: var(--${O(r)}-text-color, var(--vaadin-text-color));
    cursor: var(--vaadin-clickable-cursor);
    display: flex;
    font-size: var(--${O(r)}-font-size, inherit);
    font-weight: var(--${O(r)}-font-weight, 500);
    gap: var(--${O(r)}-gap, 0 var(--vaadin-gap-s));
    height: var(--${O(r)}-height, auto);
    outline: calc(var(--vaadin-focus-ring-width) * var(--_focus-ring, 0)) solid var(--vaadin-focus-ring-color);
    outline-offset: 1px;
    padding: var(
      --${O(r)}-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
  }

  :host([focus-ring]) {
    --_focus-ring: 1;
  }

  :host([hidden]) {
    display: none !important;
  }

  [part='toggle'] {
    color: var(--vaadin-text-color-secondary);
  }

  @media (prefers-reduced-motion: no-preference) {
    [part='toggle'] {
      transition-property: rotate;
      transition-duration: 150ms;
      animation: delay-initial-transition 1ms;
    }

    @keyframes delay-initial-transition {
      0% {
        rotate: 0deg;
      }
    }
  }

  [part='toggle']::before {
    background: currentColor;
    content: '';
    display: block;
    height: var(--vaadin-icon-size, 1lh);
    mask: var(--_vaadin-icon-chevron-down) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    width: var(--vaadin-icon-size, 1lh);
    rotate: -90deg;
  }

  :host([disabled]) {
    opacity: 0.5;
    cursor: var(--vaadin-disabled-cursor);
  }

  :host([dir='rtl']) [part='toggle']::before {
    scale: -1;
  }

  :host([opened]) [part='toggle'] {
    rotate: 90deg;
  }

  :host([dir='rtl'][opened]) [part='toggle'] {
    rotate: -90deg;
  }

  @media (forced-colors: active) {
    [part='toggle']::before {
      background: CanvasText;
    }

    :host([disabled]) {
      color: GrayText;
      opacity: 1;
    }

    :host([disabled]) [part='toggle']::before {
      background: GrayText;
    }
  }
`;var ar=class extends Lt(q(S(C(w(b))))){static get is(){return"vaadin-details-summary"}static get styles(){return Fs()}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{opened:{type:Boolean,reflectToAttribute:!0}}}render(){return g`
      <span part="toggle" aria-hidden="true"></span>
      <div part="content" role="presentation"><slot></slot></div>
    `}};x(ar);var fa=r=>class extends Dt(Ft(r)){static get properties(){return{autofocus:{type:Boolean},focusElement:{type:Object,readOnly:!0,observer:"_focusElementChanged",sync:!0},_lastTabIndex:{value:0}}}constructor(){super(),this._boundOnBlur=this._onBlur.bind(this),this._boundOnFocus=this._onFocus.bind(this)}ready(){super.ready(),this.autofocus&&!this.disabled&&requestAnimationFrame(()=>{this.focus()})}focus(t){if(this.focusElement&&!this.disabled){if(this.focusElement.focus({preventScroll:!!t?.preventScroll}),!kt(this.focusElement))return;t?.focusVisible!==!1&&this.setAttribute("focus-ring","")}}blur(){this.focusElement&&this.focusElement.blur()}click(){this.focusElement&&!this.disabled&&this.focusElement.click()}_focusElementChanged(t,i){t?(t.disabled=this.disabled,this._addFocusListeners(t),this.__forwardTabIndex(this.tabindex)):i&&this._removeFocusListeners(i)}_addFocusListeners(t){t.addEventListener("blur",this._boundOnBlur),t.addEventListener("focus",this._boundOnFocus)}_removeFocusListeners(t){t.removeEventListener("blur",this._boundOnBlur),t.removeEventListener("focus",this._boundOnFocus)}_onFocus(t){t.stopPropagation(),this.dispatchEvent(new Event("focus"))}_onBlur(t){t.stopPropagation(),this.dispatchEvent(new Event("blur"))}_shouldSetFocus(t){return t.target===this.focusElement}_shouldRemoveFocus(t){return t.target===this.focusElement}_disabledChanged(t,i){super._disabledChanged(t,i),this.focusElement&&(this.focusElement.disabled=t),t&&this.blur()}_tabindexChanged(t){this.__forwardTabIndex(t)}__forwardTabIndex(t){t!==void 0&&this.focusElement&&(this.focusElement.tabIndex=t,t!==-1&&(this.tabindex=void 0)),this.disabled&&t&&(t!==-1&&(this._lastTabIndex=t),this.tabindex=void 0),t===void 0&&this.hasAttribute("tabindex")&&this.removeAttribute("tabindex")}},Le=E(fa);var _a=r=>class extends r{static get properties(){return{stateTarget:{type:Object,observer:"_stateTargetChanged"}}}static get delegateAttrs(){return[]}static get delegateProps(){return[]}ready(){super.ready(),this._createDelegateAttrsObserver(),this._createDelegatePropsObserver()}_stateTargetChanged(t){t&&(this._ensureAttrsDelegated(),this._ensurePropsDelegated())}_createDelegateAttrsObserver(){this._createMethodObserver(`_delegateAttrsChanged(${this.constructor.delegateAttrs.join(", ")})`)}_createDelegatePropsObserver(){this._createMethodObserver(`_delegatePropsChanged(${this.constructor.delegateProps.join(", ")})`)}_ensureAttrsDelegated(){this.constructor.delegateAttrs.forEach(t=>{this._delegateAttribute(t,this[t])})}_ensurePropsDelegated(){this.constructor.delegateProps.forEach(t=>{this._delegateProperty(t,this[t])})}_delegateAttrsChanged(...t){this.constructor.delegateAttrs.forEach((i,s)=>{this._delegateAttribute(i,t[s])})}_delegatePropsChanged(...t){this.constructor.delegateProps.forEach((i,s)=>{this._delegateProperty(i,t[s])})}_delegateAttribute(t,i){this.stateTarget&&(t==="invalid"&&this._delegateAttribute("aria-invalid",i?"true":!1),typeof i=="boolean"?this.stateTarget.toggleAttribute(t,i):A(this.stateTarget,t,i))}_delegateProperty(t,i){this.stateTarget&&(this.stateTarget[t]=i)}},Ne=E(_a);var V=class extends G{#t;constructor(e,t,i,s={}){super(e,t,i,{...s,useUniqueId:!0})}initCustomNode(e){this.#e(e),this._notifyChange(e)}teardownNode(e){let t=this.getSlotChild();t&&t!==this.defaultNode?this._notifyChange(t):(this.restoreDefaultNode(),this.updateDefaultNode(this.node))}attachDefaultNode(){let e=super.attachDefaultNode();return e&&this.#e(e),e}restoreDefaultNode(){}updateDefaultNode(e){this._notifyChange(e)}observeNode(e){this.#t&&this.#t.disconnect(),this.#t=new MutationObserver(t=>{t.forEach(i=>{let s=i.target,o=s===this.node;i.type==="attributes"?o&&this.#e(s):(o||s.parentElement===this.node)&&this._notifyChange(this.node)})}),this.#t.observe(e,{attributes:!0,attributeFilter:["id"],childList:!0,subtree:!0,characterData:!0})}_notifyChange(e){this.dispatchEvent(new CustomEvent("slot-content-changed",{detail:{hasContent:$s(e),node:e}}))}#e(e){let t=!this.nodes||e===this.nodes[0];e.nodeType===Node.ELEMENT_NODE&&(!this.multiple||t)&&!e.id&&(e.id=this.defaultId)}};var Be=class extends V{static generateId(e){return super.generateId(e,"content")}constructor(e){super(e,"",null,{multiple:!0})}};var Ls=r=>class extends r{static get properties(){return{opened:{type:Boolean,value:!1,reflectToAttribute:!0,notify:!0},_contentElements:{type:Array}}}static get observers(){return["_openedOrContentChanged(opened, _contentElements)"]}constructor(){super(),this._contentController=new Be(this),this._contentController.addEventListener("slot-content-changed",t=>{let i=t.target.nodes||[];this._contentElements=i.filter(s=>s.parentNode===this)})}ready(){super.ready(),this.addController(this._contentController),this.addEventListener("click",({target:t})=>{if(this.disabled||t.localName==="a")return;let i=this.focusElement;i&&(t===i||i.contains(t))&&(this.opened=!this.opened)})}_openedOrContentChanged(t,i){i&&i.forEach(s=>{s.setAttribute("aria-hidden",t?"false":"true")})}};var He=class extends V{constructor(e,t){super(e,"summary",t)}initSingle(){super.initSingle(),this.node&&this.node===this.defaultNode&&this._notifyChange(this.node)}setSummary(e){this.summary=e,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{summary:e}=this;e&&e.trim()!==""&&this.attachDefaultNode()}updateDefaultNode(e){e&&(e.textContent=this.summary),super.updateDefaultNode(e)}};var Ns=r=>class extends Ls(Le(Ne(r))){static get properties(){return{summary:{type:String,observer:"_summaryChanged"}}}static get observers(){return["__updateAriaControls(focusElement, _contentElements)","__updateAriaExpanded(focusElement, opened)"]}static get delegateProps(){return["disabled","opened","_theme"]}constructor(){super(),this._summaryController=new He(this,"vaadin-details-summary"),this._summaryController.addEventListener("slot-content-changed",t=>{let{node:i}=t.target;this._setFocusElement(i),this.stateTarget=i,this._tooltipController.setTarget(i)}),this._tooltipController=new F(this),this._tooltipController.setPosition("bottom-start")}ready(){super.ready(),this.addController(this._summaryController),this.addController(this._tooltipController)}_delegateProperty(t,i){if(this.stateTarget){if(t==="_theme"){this._delegateAttribute("theme",i);return}super._delegateProperty(t,i)}}_setAriaDisabled(){}_summaryChanged(t){this._summaryController.setSummary(t)}__updateAriaControls(t,i){if(t&&i){let s=i[0];A(t,"aria-controls",s?.id)}}__updateAriaExpanded(t,i){t&&t.setAttribute("aria-expanded",i?"true":"false")}};var lr=class extends Ns(z(S(C(w(b))))){static get is(){return"vaadin-details"}static get styles(){return _`
      :host {
        display: block;
      }

      :host([hidden]),
      :host(:not([opened])) [part='content'] {
        display: none !important;
      }
    `}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return g`
      <slot name="summary"></slot>

      <div part="content">
        <slot></slot>
      </div>

      <slot name="tooltip"></slot>
    `}};x(lr);function Vt(r){return tr("vaadin-grid-cell-content",r)?.assignedSlot?.closest(".cell")}function j(r){return r.__cells||Array.from(r.querySelectorAll('[part~="cell"]:not([part~="details-cell"])'))}function B(r,e){[...r.children].forEach(e)}function it(r,e){j(r).forEach(e),r.__detailsCell&&e(r.__detailsCell)}function Bs(r,e,t){let i=1;r.forEach(s=>{i%10===0&&(i+=1),s._order=t+i*e,i+=1})}function Jt(r,e,t){switch(typeof t){case"boolean":r.toggleAttribute(e,t);break;case"string":r.setAttribute(e,t);break;default:r.removeAttribute(e);break}}function I(r,e,t){r.classList.toggle(e,t||t===""),r.part.toggle(e,t||t===""),r.part.length===0&&r.removeAttribute("part")}function Qt(r,e,t){r.forEach(i=>{I(i,e,t)})}function lt(r,e){let t=j(r);Object.entries(e).forEach(([i,s])=>{Jt(r,i,s);let o=`${i}-row`;I(r,o,s),Qt(t,`${o}-cell`,s)})}function dr(r,e){let t=j(r);Object.entries(e).forEach(([i,s])=>{let o=r.getAttribute(i);if(Jt(r,i,s),o){let n=`${i}-${o}-row`;I(r,n,!1),Qt(t,`${n}-cell`,!1)}if(s){let n=`${i}-${s}-row`;I(r,n,s),Qt(t,`${n}-cell`,s)}})}function rt(r,e,t,i,s){Jt(r,e,t),s&&I(r,s,!1),I(r,i||`${e}-cell`,t)}function Hs(r){return j(r).find(e=>e._content.querySelector("vaadin-grid-tree-toggle"))}var Ht=class r{constructor(e,t){this.__host=e,this.__callback=t,this.__currentSlots=[],this.__onMutation=this.__onMutation.bind(this),this.__observer=new MutationObserver(this.__onMutation),this.__observer.observe(e,{childList:!0}),this.__initialCallDebouncer=m.debounce(this.__initialCallDebouncer,k,()=>this.__onMutation())}disconnect(){this.__observer.disconnect(),this.__initialCallDebouncer.cancel(),this.__toggleSlotChangeListeners(!1)}flush(){this.__onMutation()}__toggleSlotChangeListeners(e){this.__currentSlots.forEach(t=>{e?t.addEventListener("slotchange",this.__onMutation):t.removeEventListener("slotchange",this.__onMutation)})}__onMutation(){let e=!this.__currentColumns;this.__currentColumns||=[];let t=r.getColumns(this.__host),i=t.filter(a=>!this.__currentColumns.includes(a)),s=this.__currentColumns.filter(a=>!t.includes(a)),o=this.__currentColumns.some((a,l)=>a!==t[l]);this.__currentColumns=t,this.__toggleSlotChangeListeners(!1),this.__currentSlots=[...this.__host.children].filter(a=>a instanceof HTMLSlotElement),this.__toggleSlotChangeListeners(!0),(e||i.length||s.length||o)&&this.__callback(i,s)}static __isColumnElement(e){return e.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(e.localName)}static getColumns(e){let t=[],i=e._isColumnElement||r.__isColumnElement;return[...e.children].forEach(s=>{i(s)?t.push(s):s instanceof HTMLSlotElement&&[...s.assignedElements({flatten:!0})].filter(o=>i(o)).forEach(o=>t.push(o))}),t}};var Vs=r=>class extends r{static get properties(){return{resizable:{type:Boolean,sync:!0,value(){if(this.localName==="vaadin-grid-column-group")return;let t=this.parentNode;return t?.localName==="vaadin-grid-column-group"&&t.resizable||!1}},frozen:{type:Boolean,value:!1,sync:!0},frozenToEnd:{type:Boolean,value:!1,sync:!0},rowHeader:{type:Boolean,value:!1,sync:!0},hidden:{type:Boolean,value:!1,sync:!0},header:{type:String,sync:!0},textAlign:{type:String,sync:!0},headerPartName:{type:String,sync:!0},footerPartName:{type:String,sync:!0},_lastFrozen:{type:Boolean,value:!1,sync:!0},_bodyContentHidden:{type:Boolean,value:!1,sync:!0},_firstFrozenToEnd:{type:Boolean,value:!1,sync:!0},_order:{type:Number,sync:!0},_reorderStatus:{type:Boolean,sync:!0},_emptyCells:Array,_headerCell:{type:Object,sync:!0},_footerCell:{type:Object,sync:!0},_grid:Object,__initialized:{type:Boolean,value:!0},headerRenderer:{type:Function,sync:!0},_headerRenderer:{type:Function,computed:"_computeHeaderRenderer(headerRenderer, header, __initialized)"},footerRenderer:{type:Function,sync:!0},_footerRenderer:{type:Function,computed:"_computeFooterRenderer(footerRenderer, __initialized)"}}}static get observers(){return["_widthChanged(width, _cells)","_frozenChanged(frozen, _headerCell, _footerCell, _cells)","_frozenToEndChanged(frozenToEnd, _headerCell, _footerCell, _cells)","_flexGrowChanged(flexGrow, _cells)","_textAlignChanged(textAlign, _cells)","_lastFrozenChanged(_lastFrozen)","_firstFrozenToEndChanged(_firstFrozenToEnd)","_onRendererOrBindingChanged(_renderer, _cells, _bodyContentHidden, path)","_onHeaderRendererOrBindingChanged(_headerRenderer, _headerCell, path, header)","_onFooterRendererOrBindingChanged(_footerRenderer, _footerCell)","_resizableChanged(resizable)","_reorderStatusChanged(_reorderStatus, _headerCell, _footerCell, _cells)","_hiddenChanged(hidden, _headerCell, _footerCell, _cells)","_rowHeaderChanged(rowHeader, _cells)","__headerFooterPartNameChanged(headerPartName, footerPartName)"]}get _grid(){return this._gridValue||(this._gridValue=this._findHostGrid()),this._gridValue}get _allCells(){return[].concat(this._cells||[]).concat(this._emptyCells||[]).concat(this._headerCell).concat(this._footerCell).filter(t=>t)}constructor(){super(),this._id=Bt()}connectedCallback(){super.connectedCallback(),requestAnimationFrame(()=>{this._grid&&this._cells?.forEach(t=>{t._content.parentNode||this._grid.appendChild(t._content)})})}disconnectedCallback(){super.disconnectedCallback(),requestAnimationFrame(()=>{this._grid||this._cells?.forEach(t=>{t._content.parentNode?.removeChild(t._content)})}),this._gridValue=void 0}_findHostGrid(){let t=this;for(;t&&!/^vaadin.*grid(-pro)?$/u.test(t.localName);)t=t.assignedSlot?t.assignedSlot.parentNode:t.parentNode;return t||void 0}_renderHeaderAndFooter(){this._renderHeaderCellContent(this._headerRenderer,this._headerCell),this._renderFooterCellContent(this._footerRenderer,this._footerCell)}_flexGrowChanged(t){this.parentElement?._columnPropChanged?.("flexGrow"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(i=>{i.style.flexGrow=t})}_widthChanged(t){this.parentElement?._columnPropChanged?.("width"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(i=>{i.style.width=t})}_frozenChanged(t){this.parentElement?._columnPropChanged?.("frozen",t),this._allCells.forEach(i=>{rt(i,"frozen",t)}),this._grid?._frozenCellsChanged?.()}_frozenToEndChanged(t){this.parentElement?._columnPropChanged?.("frozenToEnd",t),this._allCells.forEach(i=>{this._grid&&i.parentElement===this._grid.$.sizer||rt(i,"frozen-to-end",t)}),this._grid?._frozenCellsChanged?.()}_lastFrozenChanged(t){this._allCells.forEach(i=>{rt(i,"last-frozen",t)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._lastFrozen=t)}_firstFrozenToEndChanged(t){this._allCells.forEach(i=>{this._grid&&i.parentElement===this._grid.$.sizer||rt(i,"first-frozen-to-end",t)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._firstFrozenToEnd=t)}_rowHeaderChanged(t,i){i?.forEach(s=>{s.setAttribute("role",t?"rowheader":"gridcell")})}_generateHeader(t){return t.substr(t.lastIndexOf(".")+1).replace(/([A-Z])/gu,"-$1").toLowerCase().replace(/-/gu," ").replace(/^./u,i=>i.toUpperCase())}_reorderStatusChanged(t){let i=this.__previousReorderStatus,s=i?`reorder-${i}-cell`:"",o=`reorder-${t}-cell`;this._allCells.forEach(n=>{rt(n,"reorder-status",t,o,s)}),this.__previousReorderStatus=t}_resizableChanged(t){t!==void 0&&this._grid?.__scheduleRenderHeaderFooter?.()}_textAlignChanged(t){t!==void 0&&(this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(i=>{i._content.style.textAlign=t}))}_hiddenChanged(t){this.parentElement?._columnPropChanged?.("hidden",t),!!t!=!!this._previousHidden&&this._grid&&(t===!0&&this._cells?.forEach(i=>{i._content.parentNode?.removeChild(i._content)}),this._grid._debouncerHiddenChanged=m.debounce(this._grid._debouncerHiddenChanged,N,()=>{this._grid?._renderColumnTree?.(this._grid._columnTree)}),this._grid._debounceUpdateFrozenColumn?.(),this._grid._resetKeyboardNavigation?.()),this._previousHidden=t}_runRenderer(t,i,s){let o=s?.item&&!i.parentElement.hidden;if(!(o||t===this._headerRenderer||t===this._footerRenderer))return;let a=[i._content,this];o&&a.push(s),t.apply(this,a)}__renderCellsContent(t,i){this.hidden||!this._grid||i.forEach(s=>{if(!s.parentElement)return;let o=this._grid.__getRowModel(s.parentElement);t&&(s._renderer!==t&&this._clearCellContent(s),s._renderer=t,this._runRenderer(t,s,o))})}_clearCellContent(t){t._content.innerHTML="",delete t._content._$litPart$}_renderHeaderCellContent(t,i){!i||!t||(this.__renderCellsContent(t,[i]),this._grid?.__scheduleRenderHeaderFooter?.())}_onHeaderRendererOrBindingChanged(t,i,...s){this._renderHeaderCellContent(t,i)}__headerFooterPartNameChanged(){this._grid?.__scheduleRenderHeaderFooter?.()}_renderBodyCellsContent(t,i){!i||!t||this.__renderCellsContent(t,i)}_onRendererOrBindingChanged(t,i,...s){this._renderBodyCellsContent(t,i)}_renderFooterCellContent(t,i){!i||!t||(this.__renderCellsContent(t,[i]),this._grid?.__scheduleRenderHeaderFooter?.())}_onFooterRendererOrBindingChanged(t,i){this._renderFooterCellContent(t,i)}__setTextContent(t,i){t.textContent!==i&&(t.textContent=i)}__textHeaderRenderer(){this.__setTextContent(this._headerCell._content,this.header)}_defaultHeaderRenderer(){this.path&&this.__setTextContent(this._headerCell._content,this._generateHeader(this.path))}_defaultRenderer(t,i,{item:s}){this.path&&this.__setTextContent(t,bt(this.path,s))}_defaultFooterRenderer(){}_computeHeaderRenderer(t,i){return t||(i!=null?this.__textHeaderRenderer:this._defaultHeaderRenderer)}_computeRenderer(t){return t||this._defaultRenderer}_computeFooterRenderer(t){return t||this._defaultFooterRenderer}},js=r=>class extends Vs(q(r)){static get properties(){return{width:{type:String,value:"100px",sync:!0},flexGrow:{type:Number,value:1,sync:!0},renderer:{type:Function,sync:!0},_renderer:{type:Function,computed:"_computeRenderer(renderer, __initialized)"},path:{type:String,sync:!0},autoWidth:{type:Boolean,value:!1},_focusButtonMode:{type:Boolean,value:!1},_cells:{type:Array,sync:!0}}}_widthChanged(e){if(e==null){this.width=this.constructor.elementProperties.get("width").value;return}super._widthChanged(e)}};var hr=class extends js(C(b)){static get is(){return"vaadin-grid-column"}};x(hr);var M=r=>r??v;var Us=_`
  /* stylelint-disable no-duplicate-selectors */
  :host {
    display: flex;
    max-width: 100%;
    height: 400px;
    min-height: var(--_grid-min-height, 0);
    flex: 1 1 auto;
    align-self: stretch;
    position: relative;
    box-sizing: border-box;
    overflow: hidden;
    -webkit-tap-highlight-color: transparent;
    background: var(--vaadin-grid-background, var(--vaadin-background-color));
    border: var(--vaadin-grid-border-width, 1px) solid var(--_border-color);
    cursor: default;
    --_border-color: var(--vaadin-grid-border-color, var(--vaadin-border-color-secondary));
    --_row-border-width: var(--vaadin-grid-row-border-width, 1px);
    --_column-border-width: var(--vaadin-grid-column-border-width, 0px);
    --_default-cell-padding: var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container);
    border-radius: var(--vaadin-grid-border-radius, var(--vaadin-radius-m));
  }

  :host([hidden]),
  [hidden] {
    display: none !important;
  }

  :host([disabled]) {
    pointer-events: none;
    opacity: 0.7;
  }

  /* Variant: No outer border */
  :host([theme~='no-border']) {
    border-width: 0;
    border-radius: 0;
  }

  :host([all-rows-visible]) {
    height: auto;
    align-self: flex-start;
    min-height: auto;
    flex-grow: 0;
    flex-shrink: 0;
    width: 100%;
  }

  #scroller {
    contain: layout;
    position: relative;
    display: flex;
    width: 100%;
    min-width: 0;
    min-height: 0;
    align-self: stretch;
    overflow: hidden;
  }

  #items {
    flex-grow: 1;
    flex-shrink: 0;
    display: block;
    position: sticky;
    width: 100%;
    left: 0;
    min-height: 1px;
    z-index: 1;
  }

  #table {
    display: flex;
    flex-direction: column;
    width: 100%;
    overflow: auto;
    position: relative;
    border-radius: inherit;
    /* Workaround for a Chrome bug: new stacking context here prevents the scrollbar from getting hidden */
    z-index: 0;
  }

  #header,
  #footer {
    display: block;
    position: sticky;
    left: 0;
    width: 100%;
    z-index: 2;
  }

  :host([dir='rtl']) #items,
  :host([dir='rtl']) #header,
  :host([dir='rtl']) #footer {
    left: auto;
  }

  #header {
    top: 0;
  }

  #footer {
    bottom: 0;
  }

  .header-cell {
    text-align: inherit;
  }

  .header-cell,
  .reorder-ghost {
    font-size: var(--vaadin-grid-header-font-size, 1em);
    font-weight: var(--vaadin-grid-header-font-weight, 500);
    color: var(--vaadin-grid-header-text-color, var(--vaadin-text-color));
  }

  .row {
    display: flex;
    width: 100%;
    box-sizing: border-box;
    margin: 0;
    position: relative;
    /* Browser default tr styles use vertical-align: inherit and border-color: inherit,
       which force every row to restyle when #items, #header or #footer gets a new
       transform on horizontal scroll. Resetting them makes horizontal scrolling faster. */
    vertical-align: initial;
    border-color: initial;
  }

  .row:not(:focus-within) {
    --_non-focused-row-none: none;
  }

  .body-row[loading] ::slotted(vaadin-grid-cell-content) {
    visibility: hidden;
  }

  #scroller[column-rendering='lazy'] .body-cell:not(.frozen-cell, .frozen-to-end-cell) {
    transform: translateX(var(--_grid-lazy-columns-start));
  }

  .body-row:empty {
    height: 100%;
  }

  .cell {
    padding: 0;
    box-sizing: border-box;
  }

  .cell:where(:not(.details-cell)) {
    flex-shrink: 0;
    flex-grow: 1;
    display: flex;
    width: 100%;
    position: relative;
    align-items: center;
    white-space: nowrap;
  }

  /*
    Block borders

    ::after - row and cell focus outline
    ::before - header bottom and footer top borders that only appear when scrolling
  */

  .row::after {
    top: 0;
    bottom: calc(var(--_row-border-width) * -1);
  }

  .body-row {
    scroll-margin-bottom: var(--_row-border-width);
  }

  .cell {
    border-block: var(--_row-border-width) var(--_border-color);
    border-top-style: solid;
  }

  .cell::after {
    top: calc(var(--_row-border-width) * -1);
    bottom: calc(var(--_row-border-width) * -1);
  }

  /* Block borders / Last header row and first footer row */

  .last-header-row::before,
  .first-footer-row::before {
    position: absolute;
    inset-inline: 0;
    border-block: var(--_row-border-width) var(--_border-color);
    transform: translateX(var(--_grid-horizontal-scroll-position));
  }

  /* Block borders / First header row */

  .first-header-row-cell {
    border-top-style: none;
  }

  .first-header-row-cell::after {
    top: 0;
  }

  /* Block borders / Last header row */

  :host([overflow~='top']) .last-header-row::before {
    content: '';
    bottom: calc(var(--_row-border-width) * -1);
    border-bottom-style: solid;
  }

  /* Block borders / First body row */

  #table:not([has-header]) .first-row-cell {
    border-top-style: none;
  }

  #table:not([has-header]) .first-row-cell::after {
    top: 0;
  }

  /* Block borders / Last body row */

  #table[has-footer] .last-row::after {
    bottom: 0;
  }

  .last-row .details-cell,
  .last-row-cell:not(.details-opened-row-cell) {
    border-bottom-style: solid;
  }

  /* Block borders / Last body row without footer */

  #table:not([has-footer]) {
    /* Push the bottom border out of the row box, so the row height does not include it */
    .last-row .details-cell,
    .last-row-cell {
      margin-bottom: calc(var(--_row-border-width) * -1);
    }

    /* Treat the border outside the row box as ink overflow, so it does not extend the scroll range */
    .last-row {
      contain: layout;
    }
  }

  :host([all-rows-visible]),
  :host([overflow~='top']),
  :host([overflow~='bottom']) {
    #table:not([has-footer]) .last-row::after,
    #table:not([has-footer]) .last-row .details-cell::after,
    #table:not([has-footer]) .last-row-cell:not(.details-opened-row-cell)::after {
      bottom: 0;
    }
  }

  /* Block borders / First footer row */

  .first-footer-row::after {
    top: calc(var(--_row-border-width) * -1);
  }

  .first-footer-row-cell {
    border-top-style: none;
  }

  :host([overflow~='bottom']),
  :host(:not([overflow~='top'], [all-rows-visible])) #scroller:not([empty-state]) {
    .first-footer-row::before {
      content: '';
      top: calc(var(--_row-border-width) * -1);
      border-top-style: solid;
    }
  }

  /* Block borders / Last footer row */

  .last-footer-row::after,
  .last-footer-row-cell::after {
    bottom: 0;
  }

  /* Inline borders */

  .cell {
    border-inline: var(--_column-border-width) var(--_border-color);
  }

  .header-cell:not(.first-column-cell),
  .footer-cell:not(.first-column-cell),
  .body-cell:not(.first-column-cell) {
    border-inline-start-style: solid;
  }

  .last-frozen-cell:not(.last-column-cell) {
    border-inline-end-style: solid;

    & + .cell {
      border-inline-start-style: none;
    }
  }

  /* Row and cell background */

  .row {
    background-color: var(--vaadin-grid-row-background-color, var(--vaadin-background-color));
  }

  .cell {
    --_cell-background-image: linear-gradient(
      var(--vaadin-grid-cell-background-color, transparent),
      var(--vaadin-grid-cell-background-color, transparent)
    );

    background-color: var(--vaadin-grid-row-background-color, var(--vaadin-background-color));
    background-repeat: no-repeat;
    background-origin: padding-box;
    background-image: var(--_cell-background-image);

    /* Browser default td styles use vertical-align: inherit, which forces every
       cell in a row to restyle when the row's style changes. */
    vertical-align: initial;
  }

  .body-cell {
    --_cell-highlight-background-image: linear-gradient(
      var(--vaadin-grid-row-highlight-background-color, transparent),
      var(--vaadin-grid-row-highlight-background-color, transparent)
    );

    background-image:
      var(--_row-hover-background-image, none), var(--_row-selected-background-image, none),
      var(--_cell-highlight-background-image, none), var(--_row-odd-background-image, none),
      var(--_cell-background-image, none);
  }

  .selected-row {
    --_row-selected-background-color: var(
      --vaadin-grid-row-selected-background-color,
      color-mix(in srgb, currentColor 8%, transparent)
    );
    --_row-selected-background-image: linear-gradient(
      var(--_row-selected-background-color),
      var(--_row-selected-background-color)
    );
  }

  @media (any-hover: hover) {
    .body-row:hover {
      --_row-hover-background-color: var(--vaadin-grid-row-hover-background-color, transparent);
      --_row-hover-background-image: linear-gradient(
        var(--_row-hover-background-color),
        var(--_row-hover-background-color)
      );
    }
  }

  :host([theme~='row-stripes']) .odd-row {
    --_row-odd-background-color: var(
      --vaadin-grid-row-odd-background-color,
      color-mix(in srgb, var(--vaadin-text-color) 4%, transparent)
    );
    --_row-odd-background-image: linear-gradient(var(--_row-odd-background-color), var(--_row-odd-background-color));
  }

  /* Variant: wrap cell contents */

  :host([theme~='wrap-cell-content']) .cell:not(.details-cell) {
    white-space: normal;
  }

  /* Raise highlighted rows above others */
  .row,
  .frozen-cell,
  .frozen-to-end-cell {
    &:focus,
    &:focus-within {
      z-index: 3;
    }
  }

  .details-cell {
    position: absolute;
    bottom: 0;
    width: 100%;
  }

  ::slotted(vaadin-grid-cell-content) {
    display: block;
    overflow: hidden;
    text-overflow: var(--vaadin-grid-cell-text-overflow, ellipsis);
    padding: var(--vaadin-grid-cell-padding, var(--_default-cell-padding));
    flex: 1;
    min-height: 1lh;
    min-width: 0;
  }

  .details-cell,
  .frozen-cell,
  .frozen-to-end-cell {
    z-index: 2;
  }

  /* Empty state */
  #scroller:not([empty-state]) #emptystatebody,
  #scroller[empty-state] #items {
    display: none;
  }

  #emptystatebody {
    display: flex;
    position: sticky;
    inset: 0;
    flex: 1;
    overflow: hidden;
  }

  #emptystaterow {
    display: flex;
    flex: 1;
  }

  #emptystatecell {
    display: block;
    flex: 1;
    overflow: auto;
    padding: var(--vaadin-grid-cell-padding, var(--_default-cell-padding));
    outline: none;
    border-block: var(--_row-border-width) var(--_border-color);
  }

  #table[has-header] #emptystatecell {
    border-top-style: solid;
  }

  #table[has-footer] #emptystatecell {
    border-bottom-style: solid;
  }

  #emptystatecell:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) * -1);
  }

  /* Reordering styles */
  :host([reordering]) ::slotted(vaadin-grid-cell-content),
  :host([reordering]) .resize-handle,
  #scroller[no-content-pointer-events] ::slotted(vaadin-grid-cell-content) {
    pointer-events: none;
  }

  .reorder-ghost {
    visibility: hidden;
    position: fixed;
    pointer-events: none;
    box-shadow:
      0 0 0 1px hsla(0deg, 0%, 0%, 0.2),
      0 8px 24px -2px hsla(0deg, 0%, 0%, 0.2);
    padding: var(--vaadin-grid-cell-padding, var(--_default-cell-padding)) !important;
    border-radius: 3px;

    /* Prevent overflowing the grid in Firefox */
    top: 0;
    inset-inline-start: 0;
  }

  :host([reordering]) {
    -webkit-user-select: none;
    user-select: none;
  }

  :host([reordering]) .cell {
    /* TODO expose a custom property to control this */
    --_reorder-curtain-filter: brightness(0.9) contrast(1.1);
  }

  :host([reordering]) .cell::after {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 1;
    -webkit-backdrop-filter: var(--_reorder-curtain-filter);
    backdrop-filter: var(--_reorder-curtain-filter);
    outline: 0;
  }

  :host([reordering]) .reorder-allowed-cell {
    /* TODO expose a custom property to control this */
    --_reorder-curtain-filter: brightness(0.94) contrast(1.07);
  }

  :host([reordering]) .reorder-dragging-cell {
    --_reorder-curtain-filter: none;
  }

  /* Resizing styles */
  .resize-handle {
    position: absolute;
    top: 0;
    inset-inline-end: 0;
    height: 100%;
    cursor: col-resize;
    z-index: 1;
    opacity: 0;
    width: var(--vaadin-focus-ring-width);
    background: var(--vaadin-grid-column-resize-handle-color, var(--vaadin-focus-ring-color));
    transition: opacity 0.2s;
    translate: var(--_column-border-width);
  }

  .last-column-cell .resize-handle {
    translate: 0;
  }

  :host(:not([reordering])) #scroller:not([column-resizing]) .resize-handle:hover,
  .resize-handle:active {
    opacity: 1;
    transition-delay: 0.15s;
  }

  .resize-handle::before {
    position: absolute;
    content: '';
    height: 100%;
    width: 16px;
    translate: calc(-50% + var(--vaadin-focus-ring-width) / 2);
  }

  :host([dir='rtl']) .resize-handle::before {
    translate: calc(50% - var(--vaadin-focus-ring-width) / 2);
  }

  :is(.last-column-cell, .last-frozen-cell, .first-frozen-to-end-cell) .resize-handle::before {
    width: 8px;
    translate: 0;
  }

  :is(.last-column-cell, .last-frozen-cell) .resize-handle::before {
    inset-inline-end: 0;
  }

  .frozen-to-end-cell :is(.resize-handle, .resize-handle::before) {
    inset-inline: 0 auto;
  }

  .frozen-to-end-cell .resize-handle {
    translate: calc(var(--_column-border-width) * -1);
  }

  .first-frozen-to-end-cell {
    margin-inline-start: auto;
  }

  #scroller:is([column-resizing], [range-selecting]) {
    -webkit-user-select: none;
    user-select: none;
  }

  /* Focus outline element, also used for d'n'd indication */
  :is(.row, .cell)::after {
    position: absolute;
    z-index: 3;
    inset-inline: 0;
    pointer-events: none;
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) * -1);
  }

  .row::after {
    transform: translateX(var(--_grid-horizontal-scroll-position));
  }

  .cell:where(:not(.details-cell))::after {
    inset-inline: calc(var(--_column-border-width) * -1);
  }

  .first-column-cell::after {
    inset-inline-start: 0;
  }

  .last-column-cell::after {
    inset-inline-end: 0;
  }

  :host([navigating]) .row:focus,
  :host([navigating]) .cell:focus {
    outline: 0;
  }

  .row:focus-visible,
  .cell:focus-visible {
    outline: 0;
  }

  .row:focus-visible::after,
  .cell:focus-visible::after,
  :host([navigating]) .row:focus::after,
  :host([navigating]) .cell:focus::after {
    content: '';
  }

  /* Drag'n'drop styles */
  :host([dragover]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-grid-border-width, 1px) * -1);
  }

  /* Styles applied to draggable cell content; see _filterDragAndDrop in vaadin-grid-drag-and-drop-mixin.js. */
  ::slotted(vaadin-grid-cell-content[draggable-source]) {
    -webkit-user-drag: element;
    -webkit-user-select: none;
    user-select: none;
  }

  .row[dragover] {
    z-index: 100 !important;
  }

  .row[dragover]::after {
    content: '';
  }

  .dragover-above-row::after {
    outline: 0;
    border-top: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  .dragover-above-row:not(.first-row)::after {
    top: calc(var(--vaadin-focus-ring-width) / -2);
  }

  .dragover-below-row::after {
    outline: 0;
    border-bottom: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  .dragover-below-row:not(.last-row)::after {
    bottom: calc(var(--vaadin-focus-ring-width) / -2);
  }

  .dragstart-row-cell {
    border-block: none !important;
    padding-block: var(--_row-border-width) !important;
  }

  .dragstart-row-cell.last-column-cell {
    border-radius: 0 3px 3px 0;
  }

  .dragstart-row-cell.first-column-cell {
    border-radius: 3px 0 0 3px;
  }

  /* Indicates the number of dragged rows */
  /* TODO export custom properties to control styles */
  #scroller .dragstart-row:not([dragstart=''])::before {
    position: absolute;
    left: var(--_grid-drag-start-x);
    top: var(--_grid-drag-start-y);
    z-index: 100;
    content: attr(dragstart);
    box-sizing: border-box;
    padding: 0.3em;
    color: white;
    background-color: red;
    border-radius: 1em;
    font-size: 0.75rem;
    line-height: 1;
    font-weight: 500;
    min-width: 1.6em;
    text-align: center;
  }

  /* Sizer styles */
  #sizer {
    display: flex;
    visibility: hidden;
  }

  #sizer .details-cell,
  #sizer ::slotted(vaadin-grid-cell-content) {
    display: none !important;
  }

  #sizer .cell {
    display: block;
    flex-shrink: 0;
    line-height: 0;
    height: 0 !important;
    min-height: 0 !important;
    max-height: 0 !important;
    padding: 0 !important;
    border: none !important;
  }

  #sizer .cell::before {
    content: '-';
  }
`;var Ws=navigator.userAgent.match(/iP(?:hone|ad;(?: U;)? CPU) OS (\d+)/u),ma=Ws&&Ws[1]>=8,qs=3,Gs={_ratio:.5,_scrollerPaddingTop:0,_scrollPosition:0,_physicalSize:0,_physicalAverage:0,_physicalAverageCount:0,_physicalTop:0,_virtualCount:0,_estScrollHeight:0,_scrollHeight:0,_viewportHeight:0,_viewportWidth:0,_physicalItems:null,_physicalSizes:null,_firstVisibleIndexVal:null,_lastVisibleIndexVal:null,_maxPages:2,_templateCost:0,get _physicalBottom(){return this._physicalTop+this._physicalSize},get _scrollBottom(){return this._scrollPosition+this._viewportHeight},get _virtualEnd(){return this._virtualStart+this._physicalCount-1},get _hiddenContentSize(){return this._physicalSize-this._viewportHeight},get _maxScrollTop(){return this._estScrollHeight-this._viewportHeight+this._scrollOffset},get _maxVirtualStart(){let r=this._virtualCount;return Math.max(0,r-this._physicalCount)},get _virtualStart(){return this._virtualStartVal||0},set _virtualStart(r){r=this._clamp(r,0,this._maxVirtualStart),this._virtualStartVal=r},get _physicalStart(){return this._physicalStartVal||0},set _physicalStart(r){r%=this._physicalCount,r<0&&(r=this._physicalCount+r),this._physicalStartVal=r},get _physicalEnd(){return(this._physicalStart+this._physicalCount-1)%this._physicalCount},get _physicalCount(){return this._physicalCountVal||0},set _physicalCount(r){this._physicalCountVal=r},get _optPhysicalSize(){return this._viewportHeight===0?1/0:this._viewportHeight*this._maxPages},get _isVisible(){return!!(this.offsetWidth||this.offsetHeight)},get firstVisibleIndex(){let r=this._firstVisibleIndexVal;if(r==null){let e=this._physicalTop+this._scrollOffset;r=this._iterateItems((t,i)=>{if(e+=this._getPhysicalSizeIncrement(t),e>this._scrollPosition)return i})||0,this._firstVisibleIndexVal=r}return r},get lastVisibleIndex(){let r=this._lastVisibleIndexVal;if(r==null){let e=this._physicalTop+this._scrollOffset;this._iterateItems((t,i)=>{e<this._scrollBottom&&(r=i),e+=this._getPhysicalSizeIncrement(t)}),this._lastVisibleIndexVal=r}return r},get _scrollOffset(){return this._scrollerPaddingTop+this.scrollOffset},_scrollHandler(){let r=Math.max(0,Math.min(this._maxScrollTop,this._scrollTop)),e=r-this._scrollPosition,t=e>=0;if(this._scrollPosition=r,this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,Math.abs(e)>this._physicalSize&&this._physicalSize>0){e-=this._scrollOffset;let i=Math.round(e/this._physicalAverage);this._virtualStart+=i,this._physicalStart+=i,this._physicalTop=Math.min(Math.floor(this._virtualStart)*this._physicalAverage,this._scrollPosition),this._update()}else if(this._physicalCount>0){let i=this._getReusables(t);t?(this._physicalTop=i.physicalTop,this._virtualStart+=i.indexes.length,this._physicalStart+=i.indexes.length):(this._virtualStart-=i.indexes.length,this._physicalStart-=i.indexes.length),this._update(i.indexes,t?null:i.indexes),this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,0),k)}},_getReusables(r){let e,t,i,s=[],o=this._hiddenContentSize*this._ratio,n=this._virtualStart,a=this._virtualEnd,l=this._physicalCount,d=this._physicalTop+this._scrollOffset,c=this._physicalBottom+this._scrollOffset,h=this._scrollPosition,u=this._scrollBottom;for(r?(e=this._physicalStart,t=h-d):(e=this._physicalEnd,t=c-u);i=this._getPhysicalSizeIncrement(e),t-=i,!(s.length>=l||t<=o);)if(r){if(a+s.length+1>=this._virtualCount||d+i>=h-this._scrollOffset)break;s.push(e),d+=i,e=(e+1)%l}else{if(n-s.length<=0||d+this._physicalSize-i<=u)break;s.push(e),d-=i,e=e===0?l-1:e-1}return{indexes:s,physicalTop:d-this._scrollOffset}},_update(r,e){if(!(r&&r.length===0||this._physicalCount===0)){if(this._assignModels(r),this._updateMetrics(r),e)for(;e.length;){let t=e.pop();this._physicalTop-=this._getPhysicalSizeIncrement(t)}this._positionItems(),this._updateScrollerSize()}},_isClientFull(){return this._scrollBottom!==0&&this._physicalBottom-1>=this._scrollBottom&&this._physicalTop<=this._scrollPosition},_increasePoolIfNeeded(r){let t=this._clamp(this._physicalCount+r,qs,this._virtualCount-this._virtualStart)-this._physicalCount,i=Math.round(this._physicalCount*.5);if(!(t<0)){if(t>0){let s=window.performance.now();[].push.apply(this._physicalItems,this._createPool(t));for(let o=0;o<t;o++)this._physicalSizes.push(0);this._physicalCount+=t,this._physicalStart>this._physicalEnd&&this._isIndexRendered(this._focusedVirtualIndex)&&this._getPhysicalIndex(this._focusedVirtualIndex)<this._physicalEnd&&(this._physicalStart+=t),this._update(),this._templateCost=(window.performance.now()-s)/t,i=Math.round(this._physicalCount*.5)}this._virtualEnd>=this._virtualCount-1||i===0||(this._isClientFull()?this._physicalSize<this._optPhysicalSize&&this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,this._clamp(Math.round(50/this._templateCost),1,i)),Se):this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,i),k))}},_render(){if(!(!this.isAttached||!this._isVisible))if(this._physicalCount!==0){let r=this._getReusables(!0);this._physicalTop=r.physicalTop,this._virtualStart+=r.indexes.length,this._physicalStart+=r.indexes.length,this._update(r.indexes),this._update(),this._increasePoolIfNeeded(0)}else this._virtualCount>0&&(this.updateViewportBoundaries(),this._increasePoolIfNeeded(qs))},_itemsChanged(r){r.path==="items"&&(this._virtualStart=0,this._physicalTop=0,this._virtualCount=this.items?this.items.length:0,this._physicalIndexForKey={},this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._physicalItems||(this._physicalItems=[]),this._physicalSizes||(this._physicalSizes=[]),this._physicalStart=0,this._scrollTop>this._scrollOffset&&this._resetScrollPosition(0),this._debounce("_render",this._render,N))},_iterateItems(r,e){let t,i,s,o;if(arguments.length===2&&e){for(o=0;o<e.length;o++)if(t=e[o],i=this._computeVidx(t),(s=r.call(this,t,i))!=null)return s}else{for(t=this._physicalStart,i=this._virtualStart;t<this._physicalCount;t++,i++)if((s=r.call(this,t,i))!=null)return s;for(t=0;t<this._physicalStart;t++,i++)if((s=r.call(this,t,i))!=null)return s}},_computeVidx(r){return r>=this._physicalStart?this._virtualStart+(r-this._physicalStart):this._virtualStart+(this._physicalCount-this._physicalStart)+r},_positionItems(){this._adjustScrollPosition();let r=this._physicalTop;this._iterateItems(e=>{this.translate3d(0,`${r}px`,0,this._physicalItems[e]),r+=this._physicalSizes[e]})},_getPhysicalSizeIncrement(r){return this._physicalSizes[r]},_adjustScrollPosition(){let r=this._virtualStart===0?this._physicalTop:Math.min(this._scrollPosition+this._physicalTop,0);if(r!==0){this._physicalTop-=r;let e=this._scrollPosition;!ma&&e>0&&this._resetScrollPosition(e-r)}},_resetScrollPosition(r){this.scrollTarget&&r>=0&&(this._scrollTop=r,this._scrollPosition=this._scrollTop)},_updateScrollerSize(r){let e=this._physicalBottom+Math.max(this._virtualCount-this._physicalCount-this._virtualStart,0)*this._physicalAverage;this._estScrollHeight=e,(r||this._scrollHeight===0||this._scrollPosition>=e-this._physicalSize||Math.abs(e-this._scrollHeight)>=this._viewportHeight)&&(this.$.items.style.height=`${e}px`,this._scrollHeight=e)},scrollToIndex(r){if(typeof r!="number"||r<0||r>this.items.length-1||(vt(),this._physicalCount===0))return;r=this._clamp(r,0,this._virtualCount-1),(!this._isIndexRendered(r)||r>=this._maxVirtualStart)&&(this._virtualStart=r-1),this._assignModels(),this._updateMetrics(),this._physicalTop=this._virtualStart*this._physicalAverage;let e=this._physicalStart,t=this._virtualStart,i=0,s=this._hiddenContentSize;for(;t<r&&i<=s;)i+=this._getPhysicalSizeIncrement(e),e=(e+1)%this._physicalCount,t+=1;this._updateScrollerSize(!0),this._positionItems(),this._resetScrollPosition(this._physicalTop+this._scrollOffset+i),this._increasePoolIfNeeded(0),this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null},_resetAverage(){this._physicalAverage=0,this._physicalAverageCount=0},_resizeHandler(){this._debounce("_render",()=>{this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._isVisible?(this.updateViewportBoundaries(),this.toggleScrollListener(!0),this._resetAverage(),this._render()):this.toggleScrollListener(!1)},N)},_isIndexRendered(r){return r>=this._virtualStart&&r<=this._virtualEnd},_getPhysicalIndex(r){return(this._physicalStart+(r-this._virtualStart))%this._physicalCount},_clamp(r,e,t){return Math.min(t,Math.max(e,r))},_debounce(r,e,t){this._debouncers||(this._debouncers={}),this._debouncers[r]=m.debounce(this._debouncers[r],t,e.bind(this)),Ee(this._debouncers[r])}};var ga=1e5,cr=1e3,te=class{constructor({createElements:e,updateElement:t,scrollTarget:i,scrollContainer:s,reorderElements:o,elementsContainer:n,__disableHeightPlaceholder:a}){this.isAttached=!0,this._vidxOffset=0,this.createElements=e,this.updateElement=t,this.scrollTarget=i,this.scrollContainer=s,this.reorderElements=o,this.elementsContainer=n||s,this.__disableHeightPlaceholder=a??!1,this._maxPages=1.3,this.__placeholderHeight=200,this.__elementHeightQueue=Array(10),this.timeouts={SCROLL_REORDER:500,PREVENT_OVERSCROLL:500,FIX_INVALID_ITEM_POSITIONING:100},this.__resizeObserver=new ResizeObserver(()=>this._resizeHandler()),getComputedStyle(this.scrollTarget).overflow==="visible"&&(this.scrollTarget.style.overflow="auto"),getComputedStyle(this.scrollContainer).position==="static"&&(this.scrollContainer.style.position="relative"),this.__resizeObserver.observe(this.scrollTarget),this.scrollTarget.addEventListener("scroll",()=>this._scrollHandler()),new ResizeObserver(([{contentRect:d}])=>{let c=d.width===0&&d.height===0;!c&&this.__scrollTargetHidden&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition),this.__scrollTargetHidden=c}).observe(this.scrollTarget),this.elementsContainer.addEventListener("focusin",()=>this.__onElementFocused()),this.reorderElements&&(this.scrollTarget.addEventListener("mousedown",d=>{d.target===this.scrollTarget&&(this.__mouseDown=!0)}),this.scrollTarget.addEventListener("mouseup",()=>{this.__mouseDown=!1,this.__pendingReorder&&this.__reorderElements()}))}get scrollOffset(){return 0}get adjustedFirstVisibleIndex(){return this.firstVisibleIndex+this._vidxOffset}get adjustedLastVisibleIndex(){return this.lastVisibleIndex+this._vidxOffset}get _maxVirtualIndexOffset(){return this.size-this._virtualCount}__hasPlaceholders(){return this.__getVisibleElements().some(e=>e.__virtualizerPlaceholder)}scrollToIndex(e){if(typeof e!="number"||isNaN(e)||this.size===0||!this.scrollTarget.offsetHeight)return;delete this.__pendingScrollToIndex,this._physicalCount<=3&&this.flush(),e=this._clamp(e,0,this.size-1);let t=this.__getVisibleElements().length,i=Math.floor(e/this.size*this._virtualCount);this._virtualCount-i<t?(i=this._virtualCount-(this.size-e),this._vidxOffset=this._maxVirtualIndexOffset):i<t?e<cr?(i=e,this._vidxOffset=0):(i=cr,this._vidxOffset=e-i):this._vidxOffset=e-i,this.__skipNextVirtualIndexAdjust=!0,super.scrollToIndex(i),this.adjustedFirstVisibleIndex!==e&&this._scrollTop<this._maxScrollTop&&(this._scrollTop-=this.__getIndexScrollOffset(e)||0),this._scrollHandler(),this.__hasPlaceholders()&&(this.__pendingScrollToIndex=e)}flush(){this.scrollTarget.offsetHeight!==0&&(this._resizeHandler(),vt(),this._scrollHandler(),this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.flush(),this.__scrollReorderDebouncer&&this.__scrollReorderDebouncer.flush())}hostConnected(){this.scrollTarget.offsetParent&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition)}update(e=0,t=this.size-1){let i=[];this.__getVisibleElements().forEach(s=>{s.__virtualIndex>=e&&s.__virtualIndex<=t&&(this.__updateElement(s,s.__virtualIndex,!0),i.push(s))}),this.__afterElementsUpdated(i)}_updateMetrics(e){vt();let t=0,i=0,s=this._physicalAverageCount,o=this._physicalAverage;this._iterateItems((n,a)=>{i+=this._physicalSizes[n];let l=this._physicalSizes[n];this._physicalSizes[n]=Math.ceil(this.__getBorderBoxHeight(this._physicalItems[n])),this._physicalSizes[n]!==l&&(this.__resizeObserver.unobserve(this._physicalItems[n]),this.__resizeObserver.observe(this._physicalItems[n],{box:"border-box"})),t+=this._physicalSizes[n],this._physicalAverageCount+=this._physicalSizes[n]?1:0},e),this._physicalSize=this._physicalSize+t-i,this._physicalAverageCount!==s&&(this._physicalAverage=Math.round((o*s+t)/this._physicalAverageCount))}__getBorderBoxHeight(e){let t=getComputedStyle(e),i=parseFloat(t.height)||0;if(t.boxSizing==="border-box")return i;let s=parseFloat(t.paddingBottom)||0,o=parseFloat(t.paddingTop)||0,n=parseFloat(t.borderBottomWidth)||0,a=parseFloat(t.borderTopWidth)||0;return i+s+o+n+a}__updateElement(e,t,i){e.__virtualizerPlaceholder&&(e.style.paddingTop="",e.style.opacity="",e.__virtualizerPlaceholder=!1),!this.__preventElementUpdates&&(e.__lastUpdatedIndex!==t||i)&&(this.updateElement(e,t),e.__lastUpdatedIndex=t)}__afterElementsUpdated(e){this.__disableHeightPlaceholder||e.forEach(t=>{let i=t.offsetHeight;if(i===0)t.style.paddingTop=`${this.__placeholderHeight}px`,t.style.opacity="0",t.__virtualizerPlaceholder=!0,this.__placeholderClearDebouncer=m.debounce(this.__placeholderClearDebouncer,N,()=>this._resizeHandler());else{this.__elementHeightQueue.push(i),this.__elementHeightQueue.shift();let s=this.__elementHeightQueue.filter(o=>o!==void 0);this.__placeholderHeight=Math.round(s.reduce((o,n)=>o+n,0)/s.length)}}),this.__pendingScrollToIndex!==void 0&&!this.__hasPlaceholders()&&this.scrollToIndex(this.__pendingScrollToIndex)}__getIndexScrollOffset(e){let t=this.__getVisibleElements().find(i=>i.__virtualIndex===e);return t?this.scrollTarget.getBoundingClientRect().top-t.getBoundingClientRect().top:void 0}__restoreScrollOffset(e,t){let i=this.__getIndexScrollOffset(e);t!==void 0&&i!==void 0&&(this._scrollTop+=t-i)}get size(){return this.__size}set size(e){if(e===this.size)return;this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.cancel(),this._debouncers&&this._debouncers._increasePoolIfNeeded&&this._debouncers._increasePoolIfNeeded.cancel();let t=e>0&&this._scrollTop>0,i,s;t&&(i=this.adjustedFirstVisibleIndex,s=this.__getIndexScrollOffset(i)),this.__size=e,this.__preventElementUpdates=t,this._itemsChanged({path:"items"}),vt(),t&&(i=Math.min(i,e-1),this.scrollToIndex(i),this.__restoreScrollOffset(i,s)),this.__preventElementUpdates=!1,this._isVisible||this._assignModels(),this.elementsContainer.children.length||requestAnimationFrame(()=>this._resizeHandler()),this._updateScrollerSize(!0),this._resizeHandler(),vt(),this._debounce("_update",this._update,k)}get _scrollTop(){return this.scrollTarget.scrollTop}set _scrollTop(e){this.scrollTarget.scrollTop=e}get items(){return{length:Math.min(this.size,ga)}}get offsetHeight(){return this.scrollTarget.offsetHeight}get $(){return{items:this.scrollContainer}}updateViewportBoundaries(){this._scrollerPaddingTop=parseInt(window.getComputedStyle(this.scrollTarget)["padding-top"],10),this._viewportHeight=this.scrollTarget.offsetHeight}_createPool(e){let t=this.createElements(e),i=document.createDocumentFragment();return t.forEach(s=>{s.style.position="absolute",i.appendChild(s),this.__resizeObserver.observe(s,{box:"border-box"})}),this.elementsContainer.appendChild(i),t}_assignModels(e){let t=[];this._iterateItems((i,s)=>{let o=this._physicalItems[i];o.hidden=s>=this.size,o.hidden?delete o.__lastUpdatedIndex:(o.__virtualIndex=s+(this._vidxOffset||0),this.__updateElement(o,o.__virtualIndex),t.push(o))},e),this.__afterElementsUpdated(t)}_isClientFull(){return setTimeout(()=>{this.__clientFull=!0}),this.__clientFull||super._isClientFull()}translate3d(e,t,i,s){s.style.transform=`translateY(${t})`}toggleScrollListener(){}__getFocusedElement(){return this.__getVisibleElements().find(e=>e.matches(":focus-within"))}__nextFocusableSiblingMissing(e,t){return t.indexOf(e)===t.length-1&&this.size>e.__virtualIndex+1}__previousFocusableSiblingMissing(e,t){return t.indexOf(e)===0&&e.__virtualIndex>0}__onElementFocused(){if(!this.reorderElements)return;let e=this.__getFocusedElement();if(!e)return;let t=this.__getVisibleElements();(this.__previousFocusableSiblingMissing(e,t)||this.__nextFocusableSiblingMissing(e,t))&&this.flush();let i=this.__getVisibleElements();this.__nextFocusableSiblingMissing(e,i)?(this._scrollTop+=Math.ceil(e.getBoundingClientRect().bottom)-Math.floor(this.scrollTarget.getBoundingClientRect().bottom-1),this.flush()):this.__previousFocusableSiblingMissing(e,i)&&(this._scrollTop-=Math.ceil(this.scrollTarget.getBoundingClientRect().top+1)-Math.floor(e.getBoundingClientRect().top),this.flush())}_scrollHandler(){if(this.scrollTarget.offsetHeight===0)return;this._adjustVirtualIndexOffset(this._scrollTop-this._scrollPosition);let e=this._scrollTop-this._scrollPosition;if(super._scrollHandler(),this._physicalCount!==0){let t=e>=0,i=this._getReusables(!t);i.indexes.length&&(this._physicalTop=i.physicalTop,t?(this._virtualStart-=i.indexes.length,this._physicalStart-=i.indexes.length):(this._virtualStart+=i.indexes.length,this._physicalStart+=i.indexes.length),this._resizeHandler())}e&&(this.__fixInvalidItemPositioningDebouncer=m.debounce(this.__fixInvalidItemPositioningDebouncer,D.after(this.timeouts.FIX_INVALID_ITEM_POSITIONING),()=>this.__fixInvalidItemPositioning()),this.__overscrollDebouncer?.isActive()||(this.scrollTarget.style.overscrollBehavior="none"),this.__overscrollDebouncer=m.debounce(this.__overscrollDebouncer,D.after(this.timeouts.PREVENT_OVERSCROLL),()=>{this.scrollTarget.style.overscrollBehavior=null})),this.reorderElements&&(this.__scrollReorderDebouncer=m.debounce(this.__scrollReorderDebouncer,D.after(this.timeouts.SCROLL_REORDER),()=>this.__reorderElements())),this._scrollPosition===0&&this.firstVisibleIndex!==0&&Math.abs(e)>0&&this.scrollToIndex(0)}_resizeHandler(){super._resizeHandler();let e=this.adjustedLastVisibleIndex===this.size-1,t=this._physicalTop-this._scrollPosition;if(e&&t>0){let i=Math.ceil(t/this._physicalAverage);this._virtualStart=Math.max(0,this._virtualStart-i),this._physicalStart=Math.max(0,this._physicalStart-i),super.scrollToIndex(this._virtualCount-1),this.scrollTarget.scrollTop=this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight}}__fixInvalidItemPositioning(){if(!this.scrollTarget.isConnected)return;let e=this._physicalTop>this._scrollTop,t=this._physicalBottom<this._scrollBottom,i=this.adjustedFirstVisibleIndex===0,s=this.adjustedLastVisibleIndex===this.size-1;if(e&&!i||t&&!s){let o=t,n=this._ratio;this._ratio=0,this._scrollPosition=this._scrollTop+(o?-1:1),this._scrollHandler(),this._ratio=n}}_increasePoolIfNeeded(e){if(this._physicalCount>2&&this._physicalAverage>0&&e>0){let i=Math.ceil(this._optPhysicalSize/this._physicalAverage)-this._physicalCount;super._increasePoolIfNeeded(Math.max(e,Math.min(100,i)))}else super._increasePoolIfNeeded(e)}get _optPhysicalSize(){let e=super._optPhysicalSize;return e<=0||this.__hasPlaceholders()?e:e+this.__getItemHeightBuffer()}__getItemHeightBuffer(){if(this._physicalCount===0)return 0;let e=Math.ceil(this._viewportHeight*(this._maxPages-1)/2),t=Math.max(...this._physicalSizes);return t>Math.min(...this._physicalSizes)?Math.max(0,t-e):0}__getVisibleElements(){return Array.from(this.elementsContainer.children).filter(e=>!e.hidden)}__reorderElements(){if(this.__mouseDown){this.__pendingReorder=!0;return}this.__pendingReorder=!1;let e=this._virtualStart+(this._vidxOffset||0),t=this.__getVisibleElements(),i=this.__getFocusedElement()||t[0];if(!i)return;let s=i.__virtualIndex-e,o=t.indexOf(i)-s;if(o>0)for(let n=0;n<o;n++)this.elementsContainer.appendChild(t[n]);else if(o<0)for(let n=t.length+o;n<t.length;n++)this.elementsContainer.insertBefore(t[n],t[0]);if(ot){let{transform:n}=this.scrollTarget.style;this.scrollTarget.style.transform="translateZ(0)",setTimeout(()=>{this.scrollTarget.style.transform=n})}}_adjustVirtualIndexOffset(e){let t=this._maxVirtualIndexOffset;if(this._virtualCount>=this.size)this._vidxOffset=0;else if(this.__skipNextVirtualIndexAdjust)this.__skipNextVirtualIndexAdjust=!1;else if(Math.abs(e)>1e4){let i=this._scrollTop/(this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight);this._vidxOffset=Math.round(i*t)}else{let i=this._vidxOffset,s=cr,o=100,n,a,l=()=>{n=this.adjustedFirstVisibleIndex,a=this.__getIndexScrollOffset(n)};this._scrollTop===0?i!==0&&(l(),this._vidxOffset=0,super.scrollToIndex(0)):this.firstVisibleIndex<s&&this._vidxOffset>0&&(l(),this._vidxOffset-=Math.min(this._vidxOffset,o),super.scrollToIndex(this.firstVisibleIndex+(i-this._vidxOffset))),this._scrollTop>=this._maxScrollTop&&this._maxScrollTop>0?i!==t&&(l(),this._vidxOffset=t,super.scrollToIndex(this._virtualCount-1)):this.firstVisibleIndex>this._virtualCount-s&&this._vidxOffset<t&&(l(),this._vidxOffset+=Math.min(t-this._vidxOffset,o),super.scrollToIndex(this.firstVisibleIndex-(this._vidxOffset-i))),n!==void 0&&this.__restoreScrollOffset(n,a)}}};Object.setPrototypeOf(te.prototype,Gs);var Ve=class{constructor(e){this.__adapter=new te(e)}get firstVisibleIndex(){return this.__adapter.adjustedFirstVisibleIndex}get lastVisibleIndex(){return this.__adapter.adjustedLastVisibleIndex}get size(){return this.__adapter.size}set size(e){this.__adapter.size=e}scrollToIndex(e){this.__adapter.scrollToIndex(e)}update(e=0,t=this.size-1){this.__adapter.update(e,t)}flush(){this.__adapter.flush()}hostConnected(){this.__adapter.hostConnected()}};var Ks=r=>class extends r{static get properties(){return{accessibleName:{type:String}}}static get observers(){return["__a11yUpdateGridSize(_flatSize, _columnTree, __emptyState)","__a11yI18nChanged(__effectiveI18n)"]}__a11yI18nChanged(){this.requestContentUpdate(),this.__a11yUpdateSorters()}__a11yGetHeaderRowCount(t){return t.filter(i=>i.some(s=>s.headerRenderer||s.path&&s.header!==null||s.header)).length}__a11yGetFooterRowCount(t){return t.filter(i=>i.some(s=>s.footerRenderer)).length}__a11yUpdateGridSize(t,i,s){if(t===void 0||i===void 0)return;let o=this.__a11yGetHeaderRowCount(i),n=this.__a11yGetFooterRowCount(i),l=(s?1:t)+o+n;this.$.table.setAttribute("aria-rowcount",l);let d=i[i.length-1],c=s?1:l&&d?.length||0;this.$.table.setAttribute("aria-colcount",c),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows()}__a11yUpdateHeaderRows(){B(this.$.header,(t,i)=>{t.setAttribute("aria-rowindex",i+1)})}__a11yUpdateFooterRows(){let t=this._flatSize||0;B(this.$.footer,(i,s)=>{i.setAttribute("aria-rowindex",this.__a11yGetHeaderRowCount(this._columnTree)+t+s+1)})}__a11yUpdateRowRowindex(t){t.setAttribute("aria-rowindex",t.index+this.__a11yGetHeaderRowCount(this._columnTree)+1)}__a11yUpdateRowSelected(t,i){t.setAttribute("aria-selected",!!i),it(t,s=>{s.setAttribute("aria-selected",!!i)})}__a11yUpdateRowExpanded(t){let i=Hs(t);this.__isRowExpandable(t)?(t.setAttribute("aria-expanded","false"),i?.setAttribute("aria-expanded","false")):this.__isRowCollapsible(t)?(t.setAttribute("aria-expanded","true"),i?.setAttribute("aria-expanded","true")):(t.removeAttribute("aria-expanded"),i?.removeAttribute("aria-expanded"))}__a11yUpdateRowLevel(t,i){let s=i>0||this.__isRowCollapsible(t)||this.__isRowExpandable(t);A(t,"aria-level",s&&i+1)}__a11ySetRowDetailsCell(t,i){it(t,s=>{s!==i&&s.setAttribute("aria-controls",i.id)})}__a11yUpdateSorters(){Array.from(this.querySelectorAll("vaadin-grid-sorter")).forEach(t=>{t.__updateAccessibleName?.();let i=Vt(t);i&&i.setAttribute("aria-sort",{asc:"ascending",desc:"descending"}[String(t.direction)]||"none")})}};var va=r=>r.offsetParent&&!r.part.contains("body-cell")&&Hi(r)&&getComputedStyle(r).visibility!=="hidden",Xs=r=>class extends r{static get properties(){return{activeItem:{type:Object,notify:!0,value:null,sync:!0}}}ready(){super.ready(),this.$.scroller.addEventListener("click",this._onClick.bind(this)),this.addEventListener("cell-activate",this._activateItem.bind(this)),this.addEventListener("row-activate",this._activateItem.bind(this))}_activateItem(t){let i=t.detail.model,s=i?i.item:null;s&&(this.activeItem=this._itemsEqual(this.activeItem,s)?null:s)}_shouldPreventCellActivationOnClick(t){let{cell:i}=this._getGridEventLocation(t);return t.defaultPrevented||t.skipCellActivate||!i||i.part.contains("details-cell")||i===this.$.emptystatecell||i._content.matches(":focus-within")||this._isFocusable(t.target)||t.target instanceof HTMLLabelElement}_onClick(t){if(this._shouldPreventCellActivationOnClick(t))return;let{cell:i}=this._getGridEventLocation(t);i&&this.dispatchEvent(new CustomEvent("cell-activate",{detail:{model:this.__getRowModel(i.parentElement)}}))}_isFocusable(t){return va(t)}};function jt(r,e){return r.split(".").reduce((t,i)=>t[i],e)}function Ys(r,e,t){if(t.length===0)return!1;let i=!0;return r.forEach(({path:s})=>{if(!s||s.indexOf(".")===-1)return;let o=s.replace(/\.[^.]*$/u,"");jt(o,t[0])===void 0&&(console.warn(`Path "${s}" used for ${e} does not exist in all of the items, ${e} is disabled.`),i=!1)}),i}function je(r){return[void 0,null].indexOf(r)>=0?"":isNaN(r)?r.toString():r}function Zs(r,e){return r=je(r),e=je(e),r<e?-1:r>e?1:0}function ba(r,e){return r.sort((t,i)=>e.map(s=>s.direction==="asc"?Zs(jt(s.path,t),jt(s.path,i)):s.direction==="desc"?Zs(jt(s.path,i),jt(s.path,t)):0).reduce((s,o)=>s!==0?s:o,0))}function ya(r,e){return r.filter(t=>e.every(i=>{let s=je(jt(i.path,t)),o=je(i.value).toString().toLowerCase();return s.toString().toLowerCase().includes(o)}))}var Qs=r=>(e,t)=>{let i=r?[...r]:[];e.filters&&Ys(e.filters,"filtering",i)&&(i=ya(i,e.filters)),Array.isArray(e.sortOrders)&&e.sortOrders.length&&Ys(e.sortOrders,"sorting",i)&&(i=ba(i,e.sortOrders));let s=Math.min(i.length,e.pageSize),o=e.page*s,n=o+s,a=i.slice(o,n);t(a,i.length)};var Js=r=>class extends r{static get properties(){return{items:{type:Array,sync:!0}}}static get observers(){return["__dataProviderOrItemsChanged(dataProvider, items, isAttached, items.*)"]}__setArrayDataProvider(t){let i=Qs(this.items,{});i.__items=t,this._arrayDataProvider=i,this.size=t.length,this.dataProvider=i}_onDataProviderPageReceived(){super._onDataProviderPageReceived(),this._arrayDataProvider&&(this.size=this._flatSize)}__dataProviderOrItemsChanged(t,i,s){s&&(this._arrayDataProvider?t!==this._arrayDataProvider?(this._arrayDataProvider=void 0,this.items=void 0):i?this._arrayDataProvider.__items===i?this.clearCache():this.__setArrayDataProvider(i):(this._arrayDataProvider=void 0,this.dataProvider=void 0,this.size=0,this.clearCache()):i&&this.__setArrayDataProvider(i))}};var to=r=>class extends r{static get properties(){return{__pendingRecalculateColumnWidths:{type:Boolean,value:!0}}}static get observers(){return["__dataProviderChangedAutoWidth(dataProvider)","__columnTreeChangedAutoWidth(_columnTree)","__flatSizeChangedAutoWidth(_flatSize)"]}updated(e){super.updated(e),e.has("__hostVisible")&&!e.get("__hostVisible")&&this.__tryToRecalculateColumnWidthsIfPending()}__dataProviderChangedAutoWidth(e){this.__hasHadRenderedRowsForColumnWidthCalculation||this.recalculateColumnWidths()}__columnTreeChangedAutoWidth(e){queueMicrotask(()=>this.recalculateColumnWidths())}__flatSizeChangedAutoWidth(e){requestAnimationFrame(()=>{e&&!this.__hasHadRenderedRowsForColumnWidthCalculation?this.recalculateColumnWidths():this.__tryToRecalculateColumnWidthsIfPending()})}_onDataProviderPageLoaded(){super._onDataProviderPageLoaded(),this.__tryToRecalculateColumnWidthsIfPending()}_updateFrozenColumn(){super._updateFrozenColumn(),this.__tryToRecalculateColumnWidthsIfPending()}__getIntrinsicWidth(e){return this.__intrinsicWidthCache.has(e)||this.__calculateAndCacheIntrinsicWidths([e]),this.__intrinsicWidthCache.get(e)}__getDistributedWidth(e,t){if(e==null||e===this)return 0;let i=Math.max(this.__getIntrinsicWidth(e),this.__getDistributedWidth(this.__getParentColumnGroup(e),e));if(!t)return i;let s=e,o=i,n=s._visibleChildColumns.map(c=>this.__getIntrinsicWidth(c)).reduce((c,h)=>c+h,0),a=Math.max(0,o-n),d=this.__getIntrinsicWidth(t)/n*a;return this.__getIntrinsicWidth(t)+d}_recalculateColumnWidths(){this.__virtualizer.flush(),this.__renderHeaderFooterDebouncer?.flush(),this.__hasHadRenderedRowsForColumnWidthCalculation||=this._getRenderedRows().length>0,this.__intrinsicWidthCache=new Map;let e=this._firstVisibleIndex,t=this._lastVisibleIndex;this.__viewportRowsCache=this._getRenderedRows().filter(o=>o.index>=e&&o.index<=t);let i=this.__getAutoWidthColumns(),s=new Set;for(let o of i){let n=this.__getParentColumnGroup(o);for(;n&&!s.has(n);)s.add(n),n=this.__getParentColumnGroup(n)}this.__calculateAndCacheIntrinsicWidths([...i,...s]),i.forEach(o=>{o.width=`${this.__getDistributedWidth(o)}px`}),this.__intrinsicWidthCache.clear()}__getParentColumnGroup(e){let t=(e.assignedSlot||e).parentElement;return t&&t!==this?t:null}__setVisibleCellContentAutoWidth(e,t){e._allCells.filter(i=>this.$.items.contains(i)?this.__viewportRowsCache.includes(i.parentElement):!0).forEach(i=>{i.__measuringAutoWidth=t,i.__measuringAutoWidth?(i.__originalWidth=i.style.width,i.style.width="auto",i.style.position="absolute"):(i.style.width=i.__originalWidth,delete i.__originalWidth,i.style.position="")}),this.$.scroller.toggleAttribute("measuring-auto-width",t)}__getAutoWidthCellsMaxWidth(e){return e._allCells.reduce((t,i)=>i.__measuringAutoWidth?Math.max(t,i.offsetWidth+1):t,0)}__calculateAndCacheIntrinsicWidths(e){e.forEach(t=>this.__setVisibleCellContentAutoWidth(t,!0)),e.forEach(t=>{let i=this.__getAutoWidthCellsMaxWidth(t);this.__intrinsicWidthCache.set(t,i)}),e.forEach(t=>this.__setVisibleCellContentAutoWidth(t,!1))}recalculateColumnWidths(){if(!this.__isReadyForColumnWidthCalculation()){this.__pendingRecalculateColumnWidths=!0;return}this._recalculateColumnWidths()}__tryToRecalculateColumnWidthsIfPending(){this.__pendingRecalculateColumnWidths&&(this.__pendingRecalculateColumnWidths=!1,this.recalculateColumnWidths())}__getAutoWidthColumns(){return this._getColumns().filter(e=>!e.hidden&&e.autoWidth)}__isReadyForColumnWidthCalculation(){if(!this._columnTree)return!1;let e=this.__getAutoWidthColumns().filter(n=>!customElements.get(n.localName));if(e.length)return Promise.all(e.map(n=>customElements.whenDefined(n.localName))).then(()=>{this.__tryToRecalculateColumnWidthsIfPending()}),!1;let t=[...this.$.items.children].some(n=>n.index===void 0),i=this._debouncerHiddenChanged?.isActive(),s=this.__debounceUpdateFrozenColumn?.isActive(),o=this.clientHeight>0;return!this._dataProviderController.isLoading()&&!t&&!bs(this)&&!i&&!s&&o}};var eo=r=>class extends r{static get properties(){return{columnReorderingAllowed:{type:Boolean,value:!1},_orderBaseScope:{type:Number,value:1e7}}}static get observers(){return["_updateOrders(_columnTree)"]}ready(){super.ready(),Ct(this,"track",this._onTrackEvent),this._reorderGhost=this.shadowRoot.querySelector('[part="reorder-ghost"]'),this.addEventListener("touchstart",this._onTouchStart.bind(this)),this.addEventListener("touchmove",this._onTouchMove.bind(this)),this.addEventListener("touchend",this._onTouchEnd.bind(this)),this.addEventListener("contextmenu",this._onContextMenu.bind(this))}_onContextMenu(t){this.hasAttribute("reordering")&&(t.preventDefault(),Et||this._onTrackEnd())}_cancelReorderForMultiTouch(t){return t.touches.length>1?(clearTimeout(this._startTouchReorderTimeout),this._draggedColumn&&this._onTrackEnd(),!0):!1}_onTouchStart(t){this._cancelReorderForMultiTouch(t)||(this._startTouchReorderTimeout=setTimeout(()=>{this._onTrackStart({detail:{x:t.touches[0].clientX,y:t.touches[0].clientY}})},100))}_onTouchMove(t){this._cancelReorderForMultiTouch(t)||(this._draggedColumn&&t.preventDefault(),clearTimeout(this._startTouchReorderTimeout))}_onTouchEnd(){clearTimeout(this._startTouchReorderTimeout),this._onTrackEnd()}_onTrackEvent(t){if(t.detail.state==="start"){let i=t.composedPath(),s=i[i.indexOf(this.$.header)-2];if(!s||!s._content||s._content.matches(":focus-within")||this.$.scroller.hasAttribute("column-resizing"))return;this._touchDevice||this._onTrackStart(t)}else t.detail.state==="track"?this._onTrack(t):t.detail.state==="end"&&this._onTrackEnd(t)}_onTrackStart(t){if(!this.columnReorderingAllowed)return;let i=t.composedPath?.();if(i?.slice(0,Math.max(0,i.indexOf(this))).some(o=>o.draggable))return;let s=this._cellFromPoint(t.detail.x,t.detail.y);if(!(!s||!s.part.contains("header-cell"))){for(this.toggleAttribute("reordering",!0),this._draggedColumn=s._column;this._draggedColumn.parentElement.childElementCount===1;)this._draggedColumn=this._draggedColumn.parentElement;this._setSiblingsReorderStatus(this._draggedColumn,"allowed"),this._draggedColumn._reorderStatus="dragging",this._updateGhost(s),this._reorderGhost.style.visibility="visible",this._updateGhostPosition(t.detail.x,this._touchDevice?t.detail.y-50:t.detail.y),this._autoScroller()}}_onTrack(t){if(!this._draggedColumn)return;let i=this._cellFromPoint(t.detail.x,t.detail.y);if(!i)return;let s=this._getTargetColumn(i,this._draggedColumn);if(this._isSwapAllowed(this._draggedColumn,s)&&this._isSwappableByPosition(s,t.detail.x)){let o=this._columnTree.findIndex(c=>c.includes(s)),n=this._getColumnsInOrder(o),a=n.indexOf(this._draggedColumn),l=n.indexOf(s),d=a<l?1:-1;for(let c=a;c!==l;c+=d)this._swapColumnOrders(this._draggedColumn,n[c+d]);this.__renderHeaderFooter()}this._updateGhostPosition(t.detail.x,this._touchDevice?t.detail.y-50:t.detail.y),this._lastDragClientX=t.detail.x}_onTrackEnd(){this._draggedColumn&&(this.toggleAttribute("reordering",!1),this._draggedColumn._reorderStatus="",this._setSiblingsReorderStatus(this._draggedColumn,""),this._draggedColumn=null,this._lastDragClientX=null,this._reorderGhost.style.visibility="hidden",this.dispatchEvent(new CustomEvent("column-reorder",{detail:{columns:this._getColumnsInOrder()}})))}_getColumnsInOrder(t=this._columnTree.length-1){return this._columnTree[t].filter(i=>!i.hidden).sort((i,s)=>i._order-s._order)}_cellFromPoint(t=0,i=0){this._draggedColumn||this.$.scroller.toggleAttribute("no-content-pointer-events",!0);let s=this.shadowRoot.elementFromPoint(t,i);return this.$.scroller.toggleAttribute("no-content-pointer-events",!1),this._getCellFromElement(s)}_getCellFromElement(t){if(t){if(t._column)return t;let{parentElement:i}=t;if(i?._focusButton===t)return i}return null}_updateGhostPosition(t,i){let s=this._reorderGhost.getBoundingClientRect(),o=t-s.width/2,n=i-s.height/2,a=parseInt(this._reorderGhost._left||0),l=parseInt(this._reorderGhost._top||0);this._reorderGhost._left=a-(s.left-o),this._reorderGhost._top=l-(s.top-n),this._reorderGhost.style.transform=`translate(${this._reorderGhost._left}px, ${this._reorderGhost._top}px)`}_updateGhost(t){let i=this._reorderGhost;i.textContent=t._content.innerText;let s=window.getComputedStyle(t);return["boxSizing","display","width","height","background","alignItems","padding","border","flex-direction","overflow"].forEach(o=>{i.style[o]=s[o]}),i}_updateOrders(t){t!==void 0&&(t[0].forEach(i=>{i._order=0}),Bs(t[0],this._orderBaseScope,0))}_resetColumnOrder(){this._columnTree===void 0||this._columnTree.every(i=>i.every((s,o)=>o===0||s._order>=i[o-1]._order))||(this._columnTree=this._getColumnTree())}_setSiblingsReorderStatus(t,i){B(t.parentNode,s=>{/column/u.test(s.localName)&&this._isSwapAllowed(s,t)&&(s._reorderStatus=i)})}_autoScroller(){if(this._lastDragClientX){let t=this._lastDragClientX-this.getBoundingClientRect().right+50,i=this.getBoundingClientRect().left-this._lastDragClientX+50;t>0?this.$.table.scrollLeft+=t/10:i>0&&(this.$.table.scrollLeft-=i/10)}this._draggedColumn&&setTimeout(()=>this._autoScroller(),10)}_isSwapAllowed(t,i){if(t&&i){let s=t!==i,o=t.parentElement===i.parentElement,n=t.frozen&&i.frozen||t.frozenToEnd&&i.frozenToEnd||!t.frozen&&!t.frozenToEnd&&!i.frozen&&!i.frozenToEnd;return s&&o&&n}}_isSwappableByPosition(t,i){let s=Array.from(this.$.header.querySelectorAll('tr:not([hidden]) [part~="cell"]')).find(a=>t.contains(a._column)),o=this.$.header.querySelector("tr:not([hidden]) [reorder-status=dragging]").getBoundingClientRect(),n=s.getBoundingClientRect();return n.left>o.left?i>n.right-o.width:i<n.left+o.width}_swapColumnOrders(t,i){[t._order,i._order]=[i._order,t._order];let[s,o]=t._order<i._order?[t,i]:[i,t];[...this.$.items.children,this.$.sizer].forEach(n=>{let a=j(n),l=a.filter(c=>s.contains(c._column)),d=a.find(c=>o.contains(c._column));l.forEach(c=>d.before(c)),n.__cells&&(n.__cells=n.__cells.toSorted((c,h)=>c._column._order-h._column._order))}),[...this.$.items.children,this.$.sizer].forEach(n=>{this._updateFirstAndLastColumnForRow(n)}),this.__scheduleRenderHeaderFooter(),this._debounceUpdateFrozenColumn()}_getTargetColumn(t,i){if(t&&i){let s=t._column;for(;s.parentElement!==i.parentElement&&s!==this;)s=s.parentElement;return s.parentElement===i.parentElement?s:t._column}}};var io=r=>class extends r{ready(){super.ready();let t=this.$.scroller;Ct(t,"track",this._onHeaderTrack.bind(this)),t.addEventListener("touchstart",i=>{i.touches.length>1&&t.removeAttribute("column-resizing")}),t.addEventListener("touchmove",i=>{if(i.touches.length>1){t.removeAttribute("column-resizing");return}t.hasAttribute("column-resizing")&&i.preventDefault()}),t.addEventListener("contextmenu",i=>i.target.part.contains("resize-handle")&&i.preventDefault()),t.addEventListener("mousedown",i=>i.target.part.contains("resize-handle")&&i.preventDefault())}_onHeaderTrack(t){let i=t.target;if(i.part.contains("resize-handle")){if(t.detail.state!=="start"&&!this.$.scroller.hasAttribute("column-resizing"))return;let o=i.parentElement._column;for(this.$.scroller.toggleAttribute("column-resizing",!0);o.localName==="vaadin-grid-column-group";)o=o._childColumns.slice(0).sort((h,u)=>h._order-u._order).filter(h=>!h.hidden).pop();let n=this.__isRTL,a=t.detail.x,l=Array.from(this.$.header.querySelectorAll('[part~="row"]:last-child [part~="cell"]')),d=l.find(h=>h._column===o);if(d.offsetWidth){let h=getComputedStyle(d._content),u=10+parseInt(h.paddingLeft)+parseInt(h.paddingRight)+parseInt(h.borderLeftWidth)+parseInt(h.borderRightWidth)+parseInt(h.marginLeft)+parseInt(h.marginRight),p,f=d.offsetWidth,y=d.getBoundingClientRect();d.hasAttribute("frozen-to-end")?p=f+(n?a-y.right:y.left-a):p=f+(n?y.left-a:a-y.right),o.width=`${Math.max(u,p)}px`,o.flexGrow=0}l.slice(0,l.indexOf(d)).forEach(h=>{h._column.width=`${h.offsetWidth}px`,h._column.flexGrow=0}),this.__renderHeaderFooterDebouncer?.flush();let c=this._frozenToEndCells[0];if(c&&this.$.table.scrollWidth>this.$.table.offsetWidth){let h=c.getBoundingClientRect(),u=a-(n?h.right:h.left);(n&&u<=0||!n&&u>=0)&&(this.$.table.scrollLeft+=u)}t.detail.state==="end"&&(this.$.scroller.toggleAttribute("column-resizing",!1),this.dispatchEvent(new CustomEvent("column-resize",{detail:{resizedColumn:o}}))),this._resizeHandler()}}};var Ue=class r{context;items=[];pendingRequests={};#t={};#e;#i=0;#r=0;constructor(e,t,i,s,o){this.context=e,this.pageSize=t,this.size=i,this.parentCache=s,this.parentCacheIndex=o,this.#r=i||0}get parentItem(){return this.parentCache&&this.parentCache.items[this.parentCacheIndex]}get subCaches(){return Object.values(this.#t)}get isLoading(){return Object.keys(this.pendingRequests).length>0?!0:this.subCaches.some(e=>e.isLoading)}get flatSize(){return this.#r}get pageSize(){return this.#e}set pageSize(e){this.#e=e,this.pendingRequests={},this.subCaches.forEach(t=>{t.pageSize=e})}get size(){return this.#i}set size(e){if(this.#i!==e){if(this.#i=e,this.context.placeholder!==void 0){this.items.length=e||0;for(let i=0;i<e;i++)this.items[i]||=this.context.placeholder}this.items.length>e&&(this.items.length=e||0),Object.keys(this.pendingRequests).forEach(i=>{parseInt(i)*this.pageSize>=this.size&&delete this.pendingRequests[i]})}}recalculateFlatSize(){this.#r=!this.parentItem||this.context.isExpanded(this.parentItem)?this.size+this.subCaches.reduce((e,t)=>(t.recalculateFlatSize(),e+t.flatSize),0):0}setPage(e,t){let i=e*this.pageSize;t.forEach((s,o)=>{let n=i+o;(this.size===void 0||n<this.size)&&(this.items[n]=s)})}getSubCache(e){return this.#t[e]}removeSubCache(e){delete this.#t[e]}removeSubCaches(){this.#t={}}createSubCache(e){let t=new r(this.context,this.pageSize,0,this,e);return this.#t[e]=t,t}getFlatIndex(e){let t=Math.max(0,Math.min(this.size-1,e));return this.subCaches.reduce((i,s)=>{let o=s.parentCacheIndex;return t>o?i+s.flatSize:i},t)}};function ur(r,e,t=0){let i=e;for(let s of r.subCaches){let o=s.parentCacheIndex;if(i<=o)break;if(i<=o+s.flatSize)return ur(s,i-o-1,t+1);i-=s.flatSize}return{cache:r,item:r.items[i],index:i,page:Math.floor(i/r.pageSize),level:t}}function pr({getItemId:r},e,t,i=0,s=0){for(let o=0;o<e.items.length;o++){let n=e.items[o];if(n&&r(n)===r(t))return{cache:e,level:i,item:n,index:o,page:Math.floor(o/e.pageSize),subCache:e.getSubCache(o),flatIndex:s+e.getFlatIndex(o)}}for(let o of e.subCaches){let n=s+e.getFlatIndex(o.parentCacheIndex),a=pr({getItemId:r},o,t,i+1,n+1);if(a)return a}}function fr(r,[e,...t],i=0){e===1/0&&(e=r.size-1);let s=r.getFlatIndex(e),o=r.getSubCache(e);return o?.flatSize>0&&t.length?fr(o,t,i+s+1):i+s}var We=class extends EventTarget{host;dataProvider;dataProviderParams;isExpanded;getItemId;rootCache;placeholder;isPlaceholder;constructor(e,{size:t,pageSize:i,isExpanded:s,getItemId:o,isPlaceholder:n,placeholder:a,dataProvider:l,dataProviderParams:d}){super(),this.host=e,this.getItemId=o,this.isExpanded=s,this.placeholder=a,this.isPlaceholder=n,this.dataProvider=l,this.dataProviderParams=d,this.rootCache=this.#e(i,t)}get flatSize(){return this.rootCache.flatSize}get pageSize(){return this.rootCache.pageSize}get#t(){return{isExpanded:this.isExpanded,placeholder:this.placeholder}}isLoading(){return this.rootCache.isLoading}setPageSize(e){this.rootCache.pageSize=e}setDataProvider(e){this.dataProvider=e}recalculateFlatSize(){this.rootCache.recalculateFlatSize()}clearCache(){this.rootCache=this.#e(this.rootCache.pageSize,this.rootCache.size)}getFlatIndexContext(e){return ur(this.rootCache,e)}getItemContext(e){return pr({getItemId:this.getItemId},this.rootCache,e)}getFlatIndexByPath(e){return fr(this.rootCache,e)}ensureFlatIndexLoaded(e){let{cache:t,page:i,item:s}=this.getFlatIndexContext(e);this.#r(s)||this.#i(t,i)}ensureFlatIndexHierarchy(e){let{cache:t,item:i,index:s}=this.getFlatIndexContext(e);if(this.#r(i)&&this.isExpanded(i)&&!t.getSubCache(s)){let o=t.createSubCache(s);this.#i(o,0)}}loadFirstPage(){this.#i(this.rootCache,0)}_shouldLoadCachePage(e,t){return!0}#e(e,t){return new Ue(this.#t,e,t)}#i(e,t){if(!this.dataProvider||e.pendingRequests[t]||!this._shouldLoadCachePage(e,t))return;let i={page:t,pageSize:e.pageSize,parentItem:e.parentItem};this.dataProviderParams&&(i={...i,...this.dataProviderParams()});let s=(o,n)=>{e.pendingRequests[t]===s&&(n!==void 0?e.size=n:i.parentItem&&(e.size=o.length),e.setPage(t,o),this.recalculateFlatSize(),this.dispatchEvent(new CustomEvent("page-received")),delete e.pendingRequests[t],this.dispatchEvent(new CustomEvent("page-loaded")))};e.pendingRequests[t]=s,this.dispatchEvent(new CustomEvent("page-requested")),this.dataProvider(i,s)}#r(e){return this.isPlaceholder?!this.isPlaceholder(e):this.placeholder?e!==this.placeholder:!!e}};var ro=r=>class extends r{static get properties(){return{size:{type:Number,notify:!0,sync:!0},_flatSize:{type:Number,sync:!0},pageSize:{type:Number,value:50,observer:"_pageSizeChanged",sync:!0},dataProvider:{type:Object,notify:!0,observer:"_dataProviderChanged",sync:!0},loading:{type:Boolean,notify:!0,readOnly:!0,reflectToAttribute:!0},_hasData:{type:Boolean,value:!1,sync:!0},itemHasChildrenPath:{type:String,value:"children",observer:"__itemHasChildrenPathChanged",sync:!0},itemIdPath:{type:String,value:null,sync:!0},expandedItems:{type:Object,notify:!0,value:()=>[],sync:!0},__expandedKeys:{type:Object,computed:"__computeExpandedKeys(itemIdPath, expandedItems)"}}}static get observers(){return["_sizeChanged(size)","_expandedItemsChanged(expandedItems)"]}constructor(){super(),this._dataProviderController=new We(this,{size:this.size||0,pageSize:this.pageSize,getItemId:this.getItemId.bind(this),isExpanded:this._isExpanded.bind(this),dataProvider:this.dataProvider?this.dataProvider.bind(this):null,dataProviderParams:()=>({sortOrders:this._mapSorters(),filters:this._mapFilters()})}),this._dataProviderController.addEventListener("page-requested",this._onDataProviderPageRequested.bind(this)),this._dataProviderController.addEventListener("page-received",this._onDataProviderPageReceived.bind(this)),this._dataProviderController.addEventListener("page-loaded",this._onDataProviderPageLoaded.bind(this))}_sizeChanged(t){this._dataProviderController.rootCache.size=t,this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize}__itemHasChildrenPathChanged(t,i){!i&&t==="children"||this.requestContentUpdate()}__getRowLevel(t){let{level:i}=this._dataProviderController.getFlatIndexContext(t.index);return i}__getRowItem(t){let{item:i}=this._dataProviderController.getFlatIndexContext(t.index);return i}__ensureRowItem(t){this._dataProviderController.ensureFlatIndexLoaded(t.index)}__ensureRowHierarchy(t){this._dataProviderController.ensureFlatIndexHierarchy(t.index)}getItemId(t){return this.itemIdPath?bt(this.itemIdPath,t):t}_isExpanded(t){return this.__expandedKeys?.has(this.getItemId(t))}_hasChildren(t){return this.itemHasChildrenPath&&t&&!!bt(this.itemHasChildrenPath,t)}_expandedItemsChanged(){this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize,this.__updateVisibleRows()}__computeExpandedKeys(t,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}expandItem(t){this._isExpanded(t)||(this.expandedItems=[...this.expandedItems,t])}collapseItem(t){this._isExpanded(t)&&(this.expandedItems=this.expandedItems.filter(i=>!this._itemsEqual(i,t)))}_onDataProviderPageRequested(){this._setLoading(!0)}_onDataProviderPageReceived(){this._flatSize!==this._dataProviderController.flatSize&&(this._shouldLoadAllRenderedRowsAfterPageLoad=!0,this._flatSize=this._dataProviderController.flatSize),this._getRenderedRows().forEach(t=>this.__ensureRowHierarchy(t)),this._hasData=!0}_onDataProviderPageLoaded(){this._debouncerApplyCachedData=m.debounce(this._debouncerApplyCachedData,D.after(0),()=>{this._setLoading(!1);let t=this._shouldLoadAllRenderedRowsAfterPageLoad;this._shouldLoadAllRenderedRowsAfterPageLoad=!1,this._getRenderedRows().forEach(i=>{this.__updateRow(i),t&&this.__ensureRowItem(i)}),this.__scrollToPendingIndexes(),this.__dispatchPendingBodyCellFocus()}),this._dataProviderController.isLoading()||this._debouncerApplyCachedData.flush()}__debounceClearCache(){this.__clearCacheDebouncer=m.debounce(this.__clearCacheDebouncer,k,()=>this.clearCache())}clearCache(){this._dataProviderController.clearCache(),this._dataProviderController.rootCache.size=this.size||0,this._dataProviderController.recalculateFlatSize(),this._hasData=!1,this.__updateVisibleRows(),(!this.__virtualizer||!this.__virtualizer.size)&&this._dataProviderController.loadFirstPage()}_pageSizeChanged(t,i){this._dataProviderController.setPageSize(t),i!==void 0&&t!==i&&this.clearCache()}_checkSize(){this.size===void 0&&this._flatSize===0&&console.warn("The <vaadin-grid> needs the total number of items in order to display rows, which you can specify either by setting the `size` property, or by providing it to the second argument of the `dataProvider` function `callback` call.")}_dataProviderChanged(t,i){this._dataProviderController.setDataProvider(t?t.bind(this):null),i!==void 0&&this.clearCache(),this._ensureFirstPageLoaded(),this._debouncerCheckSize=m.debounce(this._debouncerCheckSize,D.after(2e3),this._checkSize.bind(this))}_ensureFirstPageLoaded(){this._hasData||this._dataProviderController.loadFirstPage()}_itemsEqual(t,i){return this.getItemId(t)===this.getItemId(i)}scrollToIndex(...t){if(!this.__virtualizer||!this.clientHeight||!this._columnTree){this.__pendingScrollToIndexes=t;return}let i;for(;i!==(i=this._dataProviderController.getFlatIndexByPath(t));)this._scrollToFlatIndex(i);this._dataProviderController.isLoading()&&(this.__pendingScrollToIndexes=t)}__scrollToPendingIndexes(){if(this.__pendingScrollToIndexes){let t=this.__pendingScrollToIndexes;delete this.__pendingScrollToIndexes,this.scrollToIndex(...t)}}};var ee={BETWEEN:"between",ON_TOP:"on-top",ON_TOP_OR_BETWEEN:"on-top-or-between",ON_GRID:"on-grid"},dt={ON_TOP:"on-top",ABOVE:"above",BELOW:"below",EMPTY:"empty"},so=r=>class extends r{static get properties(){return{dropMode:{type:String,sync:!0},rowsDraggable:{type:Boolean,sync:!0},dragFilter:{type:Function,sync:!0},dropFilter:{type:Function,sync:!0},__dndAutoScrollThreshold:{value:50},__draggedItems:{value:()=>[]}}}static get observers(){return["_dragDropAccessChanged(rowsDraggable, dropMode, dragFilter, dropFilter, loading)"]}constructor(){super(),this.__onDocumentDragStart=this.__onDocumentDragStart.bind(this)}ready(){super.ready(),this.$.table.addEventListener("dragstart",this._onDragStart.bind(this)),this.$.table.addEventListener("dragend",this._onDragEnd.bind(this)),this.$.table.addEventListener("dragover",this._onDragOver.bind(this)),this.$.table.addEventListener("dragleave",this._onDragLeave.bind(this)),this.$.table.addEventListener("drop",this._onDrop.bind(this)),this.$.table.addEventListener("dragenter",t=>{this.dropMode&&(t.preventDefault(),t.stopPropagation())})}connectedCallback(){super.connectedCallback(),document.addEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}disconnectedCallback(){super.disconnectedCallback(),document.removeEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}_onDragStart(t){if(this.rowsDraggable){let i=t.target;if(i.localName==="vaadin-grid-cell-content"&&(i=Vt(i)?.__parentRow),!i||i.parentNode!==this.$.items)return;if(t.stopPropagation(),this.toggleAttribute("dragging-rows",!0),this._safari){let a=i.style.transform;i.style.top=/translateY\((.*)\)/u.exec(a)[1],i.style.transform="none",requestAnimationFrame(()=>{i.style.top="",i.style.transform=a})}let s=i.getBoundingClientRect();t.dataTransfer.setDragImage(i,t.clientX-s.left,t.clientY-s.top);let o=[i];this._isSelected(i._item)&&(o=this.__getViewportRows().filter(a=>this._isSelected(a._item)).filter(a=>!this.dragFilter||this.dragFilter(this.__getRowModel(a)))),this.__draggedItems=o.map(a=>a._item),t.dataTransfer.setData("text",this.__formatDefaultTransferData(o)),lt(i,{dragstart:o.length>1?`${o.length}`:""}),this.style.setProperty("--_grid-drag-start-x",`${t.clientX-s.left+20}px`),this.style.setProperty("--_grid-drag-start-y",`${t.clientY-s.top+10}px`),requestAnimationFrame(()=>{lt(i,{dragstart:!1}),this.style.setProperty("--_grid-drag-start-x",""),this.style.setProperty("--_grid-drag-start-y",""),this.requestContentUpdate()});let n=new CustomEvent("grid-dragstart",{detail:{draggedItems:[...this.__draggedItems],setDragData:(a,l)=>t.dataTransfer.setData(a,l),setDraggedItemsCount:a=>i.setAttribute("dragstart",a)}});n.originalEvent=t,this.dispatchEvent(n)}}_onDragEnd(t){this.toggleAttribute("dragging-rows",!1),t.stopPropagation();let i=new CustomEvent("grid-dragend");i.originalEvent=t,this.dispatchEvent(i),this.__draggedItems=[],this.requestContentUpdate()}_onDragLeave(t){this.dropMode&&(t.stopPropagation(),this._clearDragStyles())}_onDragOver(t){if(this.dropMode){if(this._dropLocation=void 0,this._dragOverItem=void 0,this.__dndAutoScroll(t.clientY)){this._clearDragStyles();return}let i=t.composedPath().find(s=>s.localName==="tr");if(this.__updateRowScrollPositionProperty(i),!this._flatSize||this.dropMode===ee.ON_GRID)this._dropLocation=dt.EMPTY;else if(!i||i.parentNode!==this.$.items){if(i)return;if(this.dropMode===ee.BETWEEN||this.dropMode===ee.ON_TOP_OR_BETWEEN)i=Array.from(this.$.items.children).filter(s=>!s.hidden).pop(),this._dropLocation=dt.BELOW;else return}else{let s=i.getBoundingClientRect();if(this._dropLocation=dt.ON_TOP,this.dropMode===ee.BETWEEN){let o=t.clientY-s.top<s.bottom-t.clientY;this._dropLocation=o?dt.ABOVE:dt.BELOW}else this.dropMode===ee.ON_TOP_OR_BETWEEN&&(t.clientY-s.top<s.height/3?this._dropLocation=dt.ABOVE:t.clientY-s.top>s.height/3*2&&(this._dropLocation=dt.BELOW))}if(i?.hasAttribute("drop-disabled")){this._dropLocation=void 0;return}t.stopPropagation(),t.preventDefault(),this._dropLocation===dt.EMPTY?this.toggleAttribute("dragover",!0):i?(this._dragOverItem=i._item,i.getAttribute("dragover")!==this._dropLocation&&dr(i,{dragover:this._dropLocation})):this._clearDragStyles()}}__onDocumentDragStart(t){if(t.target.contains(this)){let i=[t.target,this.$.items,this.$.scroller],s=i.map(o=>o.style.cssText);this.$.table.scrollHeight>2e4&&(this.$.scroller.style.display="none"),pi&&(t.target.style.willChange="transform"),ot&&(this.$.items.style.flexShrink=1),requestAnimationFrame(()=>{i.forEach((o,n)=>{o.style.cssText=s[n]})})}}__dndAutoScroll(t){if(this.__dndAutoScrolling)return!0;let i=this.$.header.getBoundingClientRect().bottom,s=this.$.footer.getBoundingClientRect().top,o=i-t+this.__dndAutoScrollThreshold,n=t-s+this.__dndAutoScrollThreshold,a=0;if(n>0?a=n*2:o>0&&(a=-o*2),a){let l=this.$.table.scrollTop;if(this.$.table.scrollTop+=a,l!==this.$.table.scrollTop)return this.__dndAutoScrolling=!0,setTimeout(()=>{this.__dndAutoScrolling=!1},20),!0}}__getViewportRows(){let t=this.$.header.getBoundingClientRect().bottom,i=this.$.footer.getBoundingClientRect().top;return Array.from(this.$.items.children).filter(s=>{let o=s.getBoundingClientRect();return o.bottom>t&&o.top<i})}_clearDragStyles(){this.removeAttribute("dragover"),B(this.$.items,t=>{dr(t,{dragover:null})})}__updateDragSourceParts(t,i){lt(t,{"drag-source":this.__draggedItems.includes(i.item)})}_onDrop(t){if(this.dropMode&&this._dropLocation){t.stopPropagation(),t.preventDefault();let i=t.dataTransfer.types&&Array.from(t.dataTransfer.types).map(o=>({type:o,data:t.dataTransfer.getData(o)}));this._clearDragStyles();let s=new CustomEvent("grid-drop",{bubbles:t.bubbles,cancelable:t.cancelable,detail:{dropTargetItem:this._dragOverItem,dropLocation:this._dropLocation,dragData:i}});s.originalEvent=t,this.dispatchEvent(s)}}__formatDefaultTransferData(t){return t.map(i=>j(i).filter(s=>!s.hidden).map(s=>s._content.textContent.trim()).filter(s=>s).join("	")).join(`
`)}_dragDropAccessChanged(){this.filterDragAndDrop()}filterDragAndDrop(){B(this.$.items,t=>{t.hidden||this._filterDragAndDrop(t,this.__getRowModel(t))})}_filterDragAndDrop(t,i){let s=this.loading||t.hasAttribute("loading"),o=!this.rowsDraggable||s||this.dragFilter&&!this.dragFilter(i),n=!this.dropMode||s||this.dropFilter&&!this.dropFilter(i),a=pi?"draggable-source":"draggable";it(t,l=>{A(l._content,a,!o)}),lt(t,{"drag-disabled":!!o,"drop-disabled":!!n})}};function oo(r,e){if(!r||!e||r.length!==e.length)return!1;for(let t=0,i=r.length;t<i;t++)if(r[t]instanceof Array&&e[t]instanceof Array){if(!oo(r[t],e[t]))return!1}else if(r[t]!==e[t])return!1;return!0}var no=r=>class extends r{static get properties(){return{_columnTree:{type:Object,sync:!0}}}ready(){super.ready(),this._addNodeObserver()}_hasColumnGroups(t){return t.some(i=>i.localName==="vaadin-grid-column-group")}_getChildColumns(t){return Ht.getColumns(t)}_flattenColumnGroups(t){return t.map(i=>i.localName==="vaadin-grid-column-group"?this._getChildColumns(i):[i]).reduce((i,s)=>i.concat(s),[])}_getColumnTree(){let t=Ht.getColumns(this),i=[t],s=t;for(;this._hasColumnGroups(s);)s=this._flattenColumnGroups(s),i.push(s);return i}_debounceUpdateColumnTree(){this.__updateColumnTreeDebouncer=m.debounce(this.__updateColumnTreeDebouncer,k,()=>this._updateColumnTree())}_updateColumnTree(){let t=this._getColumnTree();oo(t,this._columnTree)||(this._columnTree=t)}_addNodeObserver(){this._observer=new Ht(this,(t,i)=>{let s=i.flatMap(n=>n._allCells),o=n=>s.filter(a=>a?._content.contains(n)).length;this.__removeSorters(this._sorters.filter(o)),this.__removeFilters(this._filters.filter(o)),this._debounceUpdateColumnTree(),this._debouncerCheckImports=m.debounce(this._debouncerCheckImports,D.after(2e3),this._checkImports.bind(this)),this._ensureFirstPageLoaded()})}_checkImports(){["vaadin-grid-column-group","vaadin-grid-filter","vaadin-grid-filter-column","vaadin-grid-tree-toggle","vaadin-grid-selection-column","vaadin-grid-sort-column","vaadin-grid-sorter"].forEach(t=>{this.querySelector(t)&&!customElements.get(t)&&console.warn(`Make sure you have imported the required module for <${t}> element.`)})}_updateFirstAndLastColumnForRow(t){j(t).forEach((i,s,o)=>{rt(i,"first-column",s===0),rt(i,"last-column",s===o.length-1)})}_isColumnElement(t){return t.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(t.localName)}};var ao=r=>class extends r{getEventContext(t){let i={},{cell:s}=this._getGridEventLocation(t);return s&&(i.section=["body","header","footer","details"].find(o=>s.part.contains(`${o}-cell`)),s._column&&(i.column=s._column),(i.section==="body"||i.section==="details")&&Object.assign(i,this.__getRowModel(s.__parentRow))),i}};var lo=r=>class extends r{static get properties(){return{_filters:{type:Array,value:()=>[]}}}constructor(){super(),this._filterChanged=this._filterChanged.bind(this),this.addEventListener("filter-changed",this._filterChanged)}_filterChanged(t){t.stopPropagation(),this.__addFilter(t.target),this.__applyFilters()}__removeFilters(t){t.length!==0&&(this._filters=this._filters.filter(i=>t.indexOf(i)<0),this.__applyFilters())}__addFilter(t){this._filters.indexOf(t)===-1&&this._filters.push(t)}__applyFilters(){this.dataProvider&&this.isAttached&&this.clearCache()}_mapFilters(){return this._filters.map(t=>({path:t.path,value:t.value}))}};var{I:xa}=Yr,ho=r=>r;var uo={HTML:1,SVG:2,MATHML:3},ie=(r,e)=>e===void 0?r?._$litType$!==void 0:r?._$litType$===e,po=r=>r?._$litType$?.h!=null;var fo=r=>r.strings===void 0,co=()=>document.createComment(""),st=(r,e,t)=>{let i=r._$AA.parentNode,s=e===void 0?r._$AB:e._$AA;if(t===void 0){let o=i.insertBefore(co(),s),n=i.insertBefore(co(),s);t=new xa(o,n,r,r.options)}else{let o=t._$AB.nextSibling,n=t._$AM,a=n!==r;if(a){let l;t._$AQ?.(r),t._$AM=r,t._$AP!==void 0&&(l=r._$AU)!==n._$AU&&t._$AP(l)}if(o!==s||a){let l=t._$AA;for(;l!==o;){let d=ho(l).nextSibling;ho(i).insertBefore(l,s),l=d}}}return t},ht=(r,e,t=r)=>(r._$AI(e,t),r),Ca={},re=(r,e=Ca)=>r._$AH=e,se=r=>r._$AH,qe=r=>{r._$AR(),r._$AA.remove()},_o=r=>{r._$AR()};var mo=r=>po(r)?r._$litType$.h:r.strings,oe=$(class extends R{constructor(r){super(r),this.et=new WeakMap}render(r){return[r]}update(r,[e]){let t=ie(this.it)?mo(this.it):null,i=ie(e)?mo(e):null;if(t!==null&&(i===null||t!==i)){let s=se(r).pop(),o=this.et.get(t);if(o===void 0){let n=document.createDocumentFragment();o=gt(v,n),o.setConnected(!1),this.et.set(t,o)}re(o,[s]),st(o,void 0,s)}if(i!==null){if(t===null||t!==i){let s=this.et.get(i);if(s!==void 0){let o=se(s).pop();_o(r),st(r,void 0,o),re(r,[o])}}this.it=e}else this.it=void 0;return this.render(e)}});var go=(r,e,t)=>{let i=new Map;for(let s=e;s<=t;s++)i.set(r[s],s);return i},_r=$(class extends R{constructor(r){if(super(r),r.type!==H.CHILD)throw Error("repeat() can only be used in text expressions")}dt(r,e,t){let i;t===void 0?t=e:e!==void 0&&(i=e);let s=[],o=[],n=0;for(let a of r)s[n]=i?i(a,n):n,o[n]=t(a,n),n++;return{values:o,keys:s}}render(r,e,t){return this.dt(r,e,t).values}update(r,[e,t,i]){let s=se(r),{values:o,keys:n}=this.dt(e,t,i);if(!Array.isArray(s))return this.ut=n,o;let a=this.ut??=[],l=[],d,c,h=0,u=s.length-1,p=0,f=o.length-1;for(;h<=u&&p<=f;)if(s[h]===null)h++;else if(s[u]===null)u--;else if(a[h]===n[p])l[p]=ht(s[h],o[p]),h++,p++;else if(a[u]===n[f])l[f]=ht(s[u],o[f]),u--,f--;else if(a[h]===n[f])l[f]=ht(s[h],o[f]),st(r,l[f+1],s[h]),h++,f--;else if(a[u]===n[p])l[p]=ht(s[u],o[p]),st(r,s[h],s[u]),u--,p++;else if(d===void 0&&(d=go(n,p,f),c=go(a,h,u)),d.has(a[h]))if(d.has(a[u])){let y=c.get(n[p]),U=y!==void 0?s[y]:null;if(U===null){let L=st(r,s[h]);ht(L,o[p]),l[p]=L}else l[p]=ht(U,o[p]),st(r,s[h],U),s[y]=null;p++}else qe(s[u]),u--;else qe(s[h]),h++;for(;p<=f;){let y=st(r,l[f+1]);ht(y,o[p]),l[p++]=y}for(;h<=u;){let y=s[h++];y!==null&&qe(y)}return this.ut=n,re(r,l),P}});var vo="important",wa=" !"+vo,mr=$(class extends R{constructor(r){if(super(r),r.type!==H.ATTRIBUTE||r.name!=="style"||r.strings?.length>2)throw Error("The `styleMap` directive must be used in the `style` attribute and must be the only part in the attribute.")}render(r){return Object.keys(r).reduce((e,t)=>{let i=r[t];return i==null?e:e+`${t=t.includes("-")?t:t.replace(/(?:^(webkit|moz|ms|o)|)(?=[A-Z])/g,"-$&").toLowerCase()}:${i};`},"")}update(r,[e]){let{style:t}=r.element;if(this.ft===void 0)return this.ft=new Set(Object.keys(e)),this.render(e);for(let i of this.ft)e[i]==null&&(this.ft.delete(i),i.includes("-")?t.removeProperty(i):t[i]=null);for(let i in e){let s=e[i];if(s!=null){this.ft.add(i);let o=typeof s=="string"&&s.endsWith(wa);i.includes("-")||o?t.setProperty(i,o?s.slice(0,-11):s,o?vo:""):t[i]=s}}return P}});var gr=class extends R{#t;#e;constructor(e){if(super(e),e.type!==H.ATTRIBUTE||e.name!=="part"||e.strings?.length>2)throw new Error("`partMap()` can only be used in the `part` attribute and must be the only binding in it.")}render(e){return` ${Object.keys(e).filter(t=>e[t]).join(" ")} `}update(e,[t]){if(this.#t===void 0)return this.#t=new Set,e.strings!==void 0&&(this.#e=new Set(e.strings.join(" ").split(/\s/u).filter(s=>s!==""))),Object.keys(t).forEach(s=>{t[s]&&!this.#e?.has(s)&&this.#t.add(s)}),this.render(t);let i=e.element.part;return this.#t.forEach(s=>{s in t||(i.remove(s),this.#t.delete(s))}),Object.keys(t).forEach(s=>{let o=!!t[s];o!==this.#t.has(s)&&!this.#e?.has(s)&&(o?(i.add(s),this.#t.add(s)):(i.remove(s),this.#t.delete(s)))}),P}},ne=$(gr);var ae=(r,e)=>{let t=r._$AN;if(t===void 0)return!1;for(let i of t)i._$AO?.(e,!1),ae(i,e);return!0},Ge=r=>{let e,t;do{if((e=r._$AM)===void 0)break;t=e._$AN,t.delete(r),r=e}while(t?.size===0)},bo=r=>{for(let e;e=r._$AM;r=e){let t=e._$AN;if(t===void 0)e._$AN=t=new Set;else if(t.has(r))break;t.add(r),Aa(e)}};function Sa(r){this._$AN!==void 0?(Ge(this),this._$AM=r,bo(this)):this._$AM=r}function Ea(r,e=!1,t=0){let i=this._$AH,s=this._$AN;if(s!==void 0&&s.size!==0)if(e)if(Array.isArray(i))for(let o=t;o<i.length;o++)ae(i[o],!1),Ge(i[o]);else i!=null&&(ae(i,!1),Ge(i));else ae(this,r)}var Aa=r=>{r.type==H.CHILD&&(r._$AP??=Ea,r._$AQ??=Sa)},Ke=class extends R{constructor(){super(...arguments),this._$AN=void 0}_$AT(e,t,i){super._$AT(e,t,i),bo(this),this.isConnected=e._$AU}_$AO(e,t=!0){e!==this.isConnected&&(this.isConnected=e,e?this.reconnected?.():this.disconnected?.()),t&&(ae(this,e),Ge(this))}setValue(e){if(fo(this._$Ct))this._$Ct._$AI(e,this);else{let t=[...this._$Ct._$AH];t[this._$Ci]=e,this._$Ct._$AI(t,this,0)}}disconnected(){}reconnected(){}};var vr=class extends Ke{#t;update(e,[t,i,{textAlign:s}={}]){return this.#t=e.parentNode,this.#t._content??=document.createElement("vaadin-grid-cell-content"),this.#t._content.slot=i,this.#t._content.style.textAlign=s??"",t.contains(this.#t._content)||t.appendChild(this.#t._content),g`<slot name="${i}"></slot>`}disconnected(){this.#t._content?.remove()}},br=$(vr);function yr(r,e,t){return e===t.length-1||r.localName==="vaadin-grid-column-group"}function Ta(r,e,t){return r.some(i=>i.hidden||!yr(i,e,t)?!1:i.headerRenderer?!0:i.header===null?!1:i.path||i.header!==void 0)}function Ia(r,e,t){return r.some(i=>i.hidden||!yr(i,e,t)?!1:i.footerRenderer)}function yo(r){return Object.fromEntries((r??"").split(" ").filter(e=>e!=="").map(e=>[e,!0]))}var xo=r=>class extends r{__scheduleRenderHeaderFooter(){this.__renderHeaderFooterDebouncer=m.debounce(this.__renderHeaderFooterDebouncer,k,()=>{this.__renderHeaderFooter()})}__renderHeaderFooter(){this.__renderHeaderFooterDebouncer?.cancel();let t=(this._columnTree??[]).map(i=>i.toSorted((s,o)=>s._order-o._order));t.flat().forEach(i=>{i._emptyCells=[]}),this.#t(t),this.#i(t),this._resetKeyboardNavigation(),this.__a11yUpdateGridSize(this._flatSize,this._columnTree,this.__emptyState)}#t(t){let i=this.#o(t,"header");gt(i.map(this.#e),this.$.header,{host:this}),this.$.table.toggleAttribute("has-header",!!this.$.header.querySelector("tr:not([hidden])")),this.$.header.querySelectorAll(".header-cell").forEach(s=>{let o=s._column;s.parentElement===this.$.header.lastElementChild||o.localName==="vaadin-grid-column-group"?o._headerCell=s:o._emptyCells.push(s)})}#e=({level:t,cells:i,isLastRow:s,isFirstRow:o,isRowVisible:n})=>{let a={"first-header-row":o,"last-header-row":s};return g`
        <tr
          role="row"
          part="row header-row${ne(a)}"
          class="row header-row${tt(a)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${_r(i,({column:l})=>l._id,({column:l,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(l.hidden)return oe(v);let u={"first-header-row-cell":o,"last-header-row-cell":s,"first-column-cell":d,"last-column-cell":c},p=h?yo(l.headerPartName):{};return oe(g`
                <th
                  role="columnheader"
                  part="cell header-cell${ne({...u,...p})}"
                  class="cell header-cell${tt(u)}"
                  style="${mr({width:l.width,"flex-grow":l.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${M(l._colSpan)}"
                  aria-colspan="${M(l._colSpan)}"
                  tabindex="-1"
                  ._column=${l}
                >
                  ${br(this,`vaadin-grid-header-cell-content-${t}-${l._id}`,{textAlign:l.textAlign})}
                  ${l.resizable?g`<div part="resize-handle" class="resize-handle"></div>`:v}
                </th>
              `)})}
        </tr>
      `};#i(t){let i=this.#o(t,"footer");gt(i.map(this.#r),this.$.footer,{host:this}),this.$.table.toggleAttribute("has-footer",!!this.$.footer.querySelector("tr:not([hidden])")),this.$.footer.querySelectorAll(".footer-cell").forEach(s=>{let o=s._column;s.parentElement===this.$.footer.firstElementChild||o.localName==="vaadin-grid-column-group"?o._footerCell=s:o._emptyCells.push(s)})}#r=({level:t,cells:i,isLastRow:s,isFirstRow:o,isRowVisible:n})=>{let a={"first-footer-row":o,"last-footer-row":s};return g`
        <tr
          role="row"
          part="row footer-row${ne(a)}"
          class="row footer-row${tt(a)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${_r(i,({column:l})=>l._id,({column:l,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(l.hidden)return oe(v);let u={"first-footer-row-cell":o,"last-footer-row-cell":s,"first-column-cell":d,"last-column-cell":c},p=h?yo(l.footerPartName):{};return oe(g`
                <td
                  role="gridcell"
                  part="cell footer-cell${ne({...u,...p})}"
                  class="cell footer-cell${tt(u)}"
                  style="${mr({width:l.width,"flex-grow":l.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${M(l._colSpan)}"
                  aria-colspan="${M(l._colSpan)}"
                  tabindex="-1"
                  ._column=${l}
                >
                  ${br(this,`vaadin-grid-footer-cell-content-${t}-${l._id}`,{textAlign:l.textAlign})}
                </td>
              `)})}
        </tr>
      `};#o(t,i){let s=t.map((n,a)=>{let l=n.filter(d=>!d.hidden);return{level:a,cells:n.map(d=>({column:d,isFirstCell:d===l.at(0),isLastCell:d===l.at(-1),isContentCell:yr(d,a,t)})),isRowVisible:i==="header"?Ta(n,a,t):Ia(n,a,t)}});i==="footer"&&(s=s.toReversed());let o=s.filter(n=>n.isRowVisible);return s.map(n=>({...n,isFirstRow:n===o.at(0),isLastRow:n===o.at(-1)}))}};function Xe(r){return r instanceof HTMLTableRowElement}function Ye(r){return r instanceof HTMLTableCellElement}function wt(r){return r.matches('[part~="details-cell"]')}var Co=r=>class extends r{static get properties(){return{_headerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_itemsFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_footerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_navigatingIsHidden:Boolean,_focusedItemIndex:{type:Number,value:0},_focusedColumnOrder:Number,_focusedCell:{type:Object,observer:"_focusedCellChanged",sync:!0},interacting:{type:Boolean,value:!1,reflectToAttribute:!0,readOnly:!0,observer:"_interactingChanged"}}}get __rowFocusMode(){return[this._headerFocusable,this._itemsFocusable,this._footerFocusable].some(Xe)}set __rowFocusMode(t){["_itemsFocusable","_footerFocusable","_headerFocusable"].forEach(i=>{let s=this[i];if(t){let o=s?.parentElement;Ye(s)?this[i]=o:Ye(o)&&(this[i]=o.parentElement)}else if(!t&&Xe(s)){let o=s.firstElementChild;this[i]=o._focusButton||o}})}get _visibleItemsCount(){return this._lastVisibleIndex-this._firstVisibleIndex-1}ready(){super.ready(),!(this._ios||this._android)&&(this.addEventListener("keydown",this._onKeyDown),this.addEventListener("keyup",this._onKeyUp),this.addEventListener("focusin",this._onFocusIn),this.addEventListener("focusout",this._onFocusOut),this.$.table.addEventListener("focusin",this._onContentFocusIn.bind(this)),this.addEventListener("mousedown",()=>{this.toggleAttribute("navigating",!1),this._isMousedown=!0,this._focusedColumnOrder=void 0}),this.addEventListener("mouseup",()=>{this._isMousedown=!1}))}_focusableChanged(t,i){i?.setAttribute("tabindex","-1"),t&&this._updateGridSectionFocusTarget(t)}_focusedCellChanged(t,i){i&&I(i,"focused-cell",!1),t&&I(t,"focused-cell",!0)}_interactingChanged(){this._updateGridSectionFocusTarget(this._headerFocusable),this._updateGridSectionFocusTarget(this._itemsFocusable),this._updateGridSectionFocusTarget(this._footerFocusable)}__updateItemsFocusable(){if(!this._itemsFocusable)return;let t=this.shadowRoot.activeElement===this._itemsFocusable;this._getRenderedRows().forEach(i=>{if(i.index===this._focusedItemIndex)if(this.__rowFocusMode)this._itemsFocusable=i;else{let s=this._itemsFocusable.parentElement,o=this._itemsFocusable;if(s){Ye(s)&&(o=s,s=s.parentElement);let n=[...s.children].indexOf(o);this._itemsFocusable=this.__getFocusable(i,i.children[n])}}}),t&&this._itemsFocusable.focus()}_onKeyDown(t){let i=t.key,s;switch(i){case"ArrowUp":case"ArrowDown":case"ArrowLeft":case"ArrowRight":case"PageUp":case"PageDown":case"Home":case"End":s="Navigation";break;case"Enter":case"Escape":case"F2":s="Interaction";break;case"Tab":s="Tab";break;case" ":s="Space";break;default:break}this._detectInteracting(t),this.interacting&&s!=="Interaction"&&(s=void 0),s&&this[`_on${s}KeyDown`](t,i)}__ensureFlatIndexInViewport(t){let i=[...this.$.items.children].find(s=>s.index===t);i?this.__scrollIntoViewport(i):this._scrollToFlatIndex(t)}__isRowExpandable(t){return this._hasChildren(t._item)&&!this._isExpanded(t._item)}__isRowCollapsible(t){return this._isExpanded(t._item)}_onNavigationKeyDown(t,i){t.preventDefault();let s=this.__isRTL,o=t.composedPath().find(Xe),n=t.composedPath().find(Ye),a=0,l=0;switch(i){case"ArrowRight":a=s?-1:1;break;case"ArrowLeft":a=s?1:-1;break;case"Home":this.__rowFocusMode||t.ctrlKey?l=-1/0:a=-1/0;break;case"End":this.__rowFocusMode||t.ctrlKey?l=1/0:a=1/0;break;case"ArrowDown":l=1;break;case"ArrowUp":l=-1;break;case"PageDown":if(this.$.items.contains(o)){let h=this.__getIndexInGroup(o,this._focusedItemIndex);this._scrollToFlatIndex(h)}l=this._visibleItemsCount;break;case"PageUp":l=-this._visibleItemsCount;break;default:break}if(this.__rowFocusMode&&!o||!this.__rowFocusMode&&!n)return;let d=s?"ArrowLeft":"ArrowRight",c=s?"ArrowRight":"ArrowLeft";if(i===d){if(this.__rowFocusMode){if(this.__isRowExpandable(o)){this.expandItem(o._item);return}this.__rowFocusMode=!1,this._onCellNavigation(o.firstElementChild,0,0);return}}else if(i===c){if(this.__rowFocusMode){if(this.__isRowCollapsible(o)){this.collapseItem(o._item);return}}else if(n===o.firstElementChild||wt(n)){this.__rowFocusMode=!0,this._onRowNavigation(o,0);return}}this.__rowFocusMode?this._onRowNavigation(o,l):this._onCellNavigation(n,a,l)}_onRowNavigation(t,i){let{dstRow:s}=this.__navigateRows(i,t);s?.focus()}__getIndexInGroup(t,i){let s=t.parentNode;return s===this.$.items?i??t.index:[...s.children].indexOf(t)}__navigateRows(t,i,s){let o=this.__getIndexInGroup(i,this._focusedItemIndex),n=i.parentNode,a=(n===this.$.items?this._flatSize:n.children.length)-1,l=Math.max(0,Math.min(o+t,a));if(n!==this.$.items){if(l>o)for(;l<a&&n.children[l].hidden;)l+=1;else if(l<o)for(;l>0&&n.children[l].hidden;)l-=1;return this.toggleAttribute("navigating",!0),{dstRow:n.children[l]}}let d=!1;if(s){let c=wt(s);if(n===this.$.items){let h=i._item,{item:u}=this._dataProviderController.getFlatIndexContext(l);c?d=t===0:d=t===1&&this._isDetailsOpened(h)||t===-1&&l!==o&&this._isDetailsOpened(u),d!==c&&(t===1&&d||t===-1&&!d)&&(l=o)}}return this.__ensureFlatIndexInViewport(l),this._focusedItemIndex=l,this.toggleAttribute("navigating",!0),{dstRow:[...n.children].find(c=>!c.hidden&&c.index===l),dstIsRowDetails:d}}_onCellNavigation(t,i,s){let o=t.parentNode,{dstRow:n,dstIsRowDetails:a}=this.__navigateRows(s,o,t);if(!n)return;let l=wt(t),d=o.parentNode;if(this._focusedColumnOrder===void 0&&(l?this._focusedColumnOrder=0:this._focusedColumnOrder=t._column._order),a)[...n.children].find(wt).focus();else{let c=this.__getIndexInGroup(n,this._focusedItemIndex),h=this._getColumns(d,c).filter(T=>!T.hidden),u=h.map(T=>T._order).sort((T,K)=>T-K),p=u.length-1,f=u.indexOf(u.slice(0).sort((T,K)=>Math.abs(T-this._focusedColumnOrder)-Math.abs(K-this._focusedColumnOrder))[0]),y=s===0&&l?f:Math.max(0,Math.min(f+i,p));y!==f&&(this._focusedColumnOrder=void 0);let U=h.find(T=>T._order===u[y]),L;if(this.$.items.contains(t)){let T=[...this.$.sizer.children].find(K=>K._column===U);this._lazyColumns&&(this.__isColumnInViewport(T._column)||T.scrollIntoView(),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition()),L=[...n.children].find(K=>K._column===T._column),this._scrollHorizontallyToCell(L)}else L=[...n.children].find(T=>T._column.contains(U)),this._scrollHorizontallyToCell(L);L.focus({preventScroll:!0})}}_onInteractionKeyDown(t,i){let s=t.composedPath()[0],o=s.localName==="input"&&!/^(button|checkbox|color|file|image|radio|range|reset|submit)$/iu.test(s.type),n;switch(i){case"Enter":n=this.interacting?!o:!0;break;case"Escape":n=!1;break;case"F2":n=!this.interacting;break;default:break}let{cell:a}=this._getGridEventLocation(t);if(this.interacting!==n&&a!==null)if(n){let l=a._content.querySelector("[focus-target]")||[...a._content.querySelectorAll("*")].find(d=>this._isFocusable(d));l&&(t.preventDefault(),l.focus(),this._setInteracting(!0),this.toggleAttribute("navigating",!1))}else t.preventDefault(),this._focusedColumnOrder=void 0,a.focus(),this._setInteracting(!1),this.toggleAttribute("navigating",!0);i==="Escape"&&this._hideTooltip(!0)}_predictFocusStepTarget(t,i){let s=[this.$.table,this._headerFocusable,this.__emptyState?this.$.emptystatecell:this._itemsFocusable,this._footerFocusable,this.$.focusexit],o=s.indexOf(t);for(o+=i;o>=0&&o<=s.length-1;){let a=s[o];if(a&&!this.__rowFocusMode&&(a=s[o].parentNode),!a||a.hidden)o+=i;else break}let n=s[o];if(n&&!this.__isHorizontallyInViewport(n)){let a=this._getColumnsInOrder().find(l=>this.__isColumnInViewport(l));if(a)if(n===this._headerFocusable)n=a._headerCell;else if(n===this._itemsFocusable){let l=n._column._cells.indexOf(n);n=a._cells[l]}else n===this._footerFocusable&&(n=a._footerCell)}return n}_onTabKeyDown(t){let i=this._predictFocusStepTarget(t.composedPath()[0],t.shiftKey?-1:1);i&&(t.stopPropagation(),i===this._itemsFocusable&&(this.__ensureFlatIndexInViewport(this._focusedItemIndex),this.__updateItemsFocusable(),i=this._itemsFocusable),i.focus(),i!==this.$.table&&i!==this.$.focusexit&&t.preventDefault(),this.toggleAttribute("navigating",!0))}_onSpaceKeyDown(t){t.preventDefault();let i=t.composedPath()[0],s=Xe(i);(s||!i._content||!i._content.firstElementChild)&&this.dispatchEvent(new CustomEvent(s?"row-activate":"cell-activate",{detail:{model:this.__getRowModel(s?i:i.parentElement)}}))}_onKeyUp(t){if(!/^( |SpaceBar)$/u.test(t.key)||this.interacting)return;t.preventDefault();let i=t.composedPath()[0],s=i._content?.firstElementChild||i,o=this.hasAttribute("navigating"),n=new MouseEvent("click",{shiftKey:t.shiftKey,bubbles:!0,composed:!0,cancelable:!0});n.skipCellActivate=s===i,s.dispatchEvent(n),this.toggleAttribute("navigating",o)}_onFocusIn(t){this._isMousedown||this.toggleAttribute("navigating",!0);let i=t.composedPath()[0];i===this.$.table||i===this.$.focusexit?(this._isMousedown||this._predictFocusStepTarget(i,i===this.$.table?1:-1).focus(),this._setInteracting(!1)):this._detectInteracting(t)}_onFocusOut(t){this.toggleAttribute("navigating",!1),this._detectInteracting(t),this._hideTooltip(),this._focusedCell=null}_onContentFocusIn(t){let{section:i,cell:s,row:o}=this._getGridEventLocation(t);if(!(!s&&!this.__rowFocusMode)&&(this._detectInteracting(t),i&&(s||o)))if(this._activeRowGroup=i,i===this.$.header?this._headerFocusable=this.__getFocusable(o,s):i===this.$.items?(this._itemsFocusable=this.__getFocusable(o,s),this._focusedItemIndex=o.index):i===this.$.footer&&(this._footerFocusable=this.__getFocusable(o,s)),s){let n=this.getEventContext(t);this.__pendingBodyCellFocus=this.loading&&n.section==="body",!this.__pendingBodyCellFocus&&s!==this.$.emptystatecell&&s.dispatchEvent(new CustomEvent("cell-focus",{bubbles:!0,composed:!0,detail:{context:n}})),this._focusedCell=s._focusButton||s,nt()&&t.target===s&&this._showTooltip(t)}else this._focusedCell=null}__dispatchPendingBodyCellFocus(){this.__pendingBodyCellFocus&&this.shadowRoot.activeElement===this._itemsFocusable&&this._itemsFocusable.dispatchEvent(new Event("focusin",{bubbles:!0,composed:!0}))}__getFocusable(t,i){return this.__rowFocusMode?t:i._focusButton||i}_detectInteracting(t){let i=t.composedPath().some(s=>s.localName==="slot"&&this.shadowRoot.contains(s));this._setInteracting(i),this.__updateHorizontalScrollPosition()}_updateGridSectionFocusTarget(t){if(!t)return;let i=this._getGridSectionFromFocusTarget(t),s=this.interacting&&i===this._activeRowGroup;t.tabIndex=s?-1:0}_preventScrollerRotatingCellFocus(){this._activeRowGroup===this.$.items&&(this.__preventScrollerRotatingCellFocusDebouncer=m.debounce(this.__preventScrollerRotatingCellFocusDebouncer,N,()=>{let t=this._activeRowGroup===this.$.items;this._getRenderedRows().some(s=>s.index===this._focusedItemIndex)?(this.__updateItemsFocusable(),t&&!this.__rowFocusMode&&(this._focusedCell=this._itemsFocusable),this._navigatingIsHidden&&(this.toggleAttribute("navigating",!0),this._navigatingIsHidden=!1)):t&&(this._focusedCell=null,this.hasAttribute("navigating")&&(this._navigatingIsHidden=!0,this.toggleAttribute("navigating",!1)))}))}_getColumns(t,i){let s=this._columnTree.length-1;return t===this.$.header?s=i:t===this.$.footer&&(s=this._columnTree.length-1-i),this._columnTree[s]}__isValidFocusable(t){return this.$.table.contains(t)&&t.offsetHeight}_resetKeyboardNavigation(){if(!this.$&&this.performUpdate&&this.performUpdate(),["header","footer"].forEach(t=>{if(!this.__isValidFocusable(this[`_${t}Focusable`])){let i=[...this.$[t].children].find(o=>o.offsetHeight),s=i?[...i.children].find(o=>!o.hidden):null;i&&s&&(this[`_${t}Focusable`]=this.__getFocusable(i,s))}}),!this.__isValidFocusable(this._itemsFocusable)&&this.$.items.firstElementChild){let t=this.__getFirstVisibleItem(),i=t?[...t.children].find(s=>!s.hidden):null;i&&t&&(this._focusedColumnOrder=void 0,this._itemsFocusable=this.__getFocusable(t,i))}else this.__updateItemsFocusable()}_scrollHorizontallyToCell(t){if(t.hasAttribute("frozen")||t.hasAttribute("frozen-to-end")||wt(t))return;let i=t.getBoundingClientRect(),s=t.parentNode,o=Array.from(s.children).indexOf(t),n=this.$.table.getBoundingClientRect(),a=this.$.table.clientWidth-this.$.table.offsetWidth,l=n.left-(this.__isRTL?a:0),d=n.right+(this.__isRTL?0:a);for(let c=o-1;c>=0;c--){let h=s.children[c];if(!(h.hasAttribute("hidden")||wt(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){l=h.getBoundingClientRect().right;break}}for(let c=o+1;c<s.children.length;c++){let h=s.children[c];if(!(h.hasAttribute("hidden")||wt(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){d=h.getBoundingClientRect().left;break}}i.left<l&&(this.$.table.scrollLeft+=i.left-l),i.right>d&&(this.$.table.scrollLeft+=i.right-d)}_getGridEventLocation(t){let i=t.__composedPath||t.composedPath(),s=i.indexOf(this.$.table),o=s>=1?i[s-1]:null,n=s>=2?i[s-2]:null,a=s>=3?i[s-3]:null;return{section:o,row:n,cell:a}}_getGridSectionFromFocusTarget(t){return t===this._headerFocusable?this.$.header:t===this._itemsFocusable?this.$.items:t===this._footerFocusable?this.$.footer:null}};var wo=r=>class extends r{static get properties(){return{__hostVisible:{type:Boolean,value:!1},__tableRect:Object,__headerRect:Object,__itemsRect:Object,__footerRect:Object}}ready(){super.ready();let e=new ResizeObserver(t=>{t.findLast(({target:l})=>l===this)&&(this.__hostVisible=this.checkVisibility());let s=t.findLast(({target:l})=>l===this.$.table);s&&(this.__tableRect=s.contentRect);let o=t.findLast(({target:l})=>l===this.$.header);o&&(this.__headerRect=o.contentRect);let n=t.findLast(({target:l})=>l===this.$.items);n&&(this.__itemsRect=n.contentRect);let a=t.findLast(({target:l})=>l===this.$.footer);a&&(this.__footerRect=a.contentRect)});e.observe(this),e.observe(this.$.table),e.observe(this.$.header),e.observe(this.$.items),e.observe(this.$.footer)}};var So=r=>class extends r{static get properties(){return{detailsOpenedItems:{type:Array,value:()=>[],sync:!0},rowDetailsRenderer:{type:Function,sync:!0},_detailsCells:{type:Array},__detailsOpenedKeys:{type:Object,computed:"__computeDetailsOpenedKeys(itemIdPath, detailsOpenedItems)"}}}static get observers(){return["_detailsOpenedItemsChanged(detailsOpenedItems, rowDetailsRenderer)","_rowDetailsRendererChanged(rowDetailsRenderer)"]}ready(){super.ready(),this._detailsCellResizeObserver=new ResizeObserver(t=>{t.forEach(({target:i})=>{this._updateDetailsCellHeight(i.parentElement)})})}_rowDetailsRendererChanged(t){t&&this._columnTree&&this._getRenderedRows().forEach(i=>{if(!i.querySelector("[part~=details-cell]")){this.__initRow(i,this._columnTree[this._columnTree.length-1]),this.__updateRow(i);return}i.hasAttribute("details-opened")&&this.__updateRow(i)})}_detailsOpenedItemsChanged(t,i){this._getRenderedRows().forEach(s=>{s.hasAttribute("details-opened")!==!!(i&&this._isDetailsOpened(s._item))&&this.__updateRow(s)})}_configureDetailsCell(t){I(t,"cell",!0),I(t,"details-cell",!0),t.toggleAttribute("frozen",!0),this._detailsCellResizeObserver.observe(t)}_toggleDetailsCell(t,i){let s=t.querySelector('[part~="details-cell"]');s&&(s.hidden=!i,!s.hidden&&this.rowDetailsRenderer&&(s._renderer=this.rowDetailsRenderer))}_updateDetailsCellHeight(t){let i=t.querySelector('[part~="details-cell"]');i&&(this.__updateDetailsRowPadding(t,i),requestAnimationFrame(()=>this.__updateDetailsRowPadding(t,i)))}__updateDetailsRowPadding(t,i){i.hidden?t.style.removeProperty("padding-bottom"):t.style.setProperty("padding-bottom",`${i.offsetHeight}px`)}_updateDetailsCellHeights(){this._getRenderedRows().forEach(t=>{this._updateDetailsCellHeight(t)})}_isDetailsOpened(t){return this.__detailsOpenedKeys?.has(this.getItemId(t))}__computeDetailsOpenedKeys(t,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}openItemDetails(t){this._isDetailsOpened(t)||(this.detailsOpenedItems=[...this.detailsOpenedItems,t])}closeItemDetails(t){this._isDetailsOpened(t)&&(this.detailsOpenedItems=this.detailsOpenedItems.filter(i=>!this._itemsEqual(i,t)))}};function Eo(r,e){let{scrollLeft:t}=r;return e!=="rtl"?t:r.scrollWidth-r.clientWidth+t}var Ze=class{#t;#e;#i;constructor(e,t){this.host=e,this.scrollTarget=t||e}hostConnected(){this.initialized||(this.initialized=!0,this.observe())}observe(){let{host:e}=this;this.#t=new ResizeObserver(()=>this.#r()),this.#t.observe(e),[...e.children].forEach(t=>{this.#t.observe(t)}),this.#e=new MutationObserver(t=>{t.forEach(({addedNodes:i,removedNodes:s})=>{i.forEach(o=>{o.nodeType===Node.ELEMENT_NODE&&this.#t.observe(o)}),s.forEach(o=>{o.nodeType===Node.ELEMENT_NODE&&this.#t.unobserve(o)}),i.length===0&&s.length>0&&this.#s({sync:!0})})}),this.#e.observe(e,{childList:!0}),this.scrollTarget.addEventListener("scroll",this.#o)}#r(){this.#s({sync:!1})}#o=()=>{this.#s({sync:!0})};#s({sync:e}){cancelAnimationFrame(this.#i);let t=this.#n();e?this.#a(t):this.#i=requestAnimationFrame(()=>this.#a(t))}#n(){let e=this.scrollTarget,t="";e.scrollTop>0&&(t+=" top"),Math.ceil(e.scrollTop)<Math.ceil(e.scrollHeight-e.clientHeight)&&(t+=" bottom");let i=Math.abs(e.scrollLeft);return i>0&&(t+=" start"),Math.ceil(i)<Math.ceil(e.scrollWidth-e.clientWidth)&&(t+=" end"),{overflow:t.trim()}}#a({overflow:e}){A(this.host,"overflow",e)}};var Ao={SCROLLING:500,UPDATE_CONTENT_VISIBILITY:100},To=r=>class extends r{static get properties(){return{columnRendering:{type:String,value:"eager",sync:!0},_frozenCells:{type:Array,value:()=>[]},_frozenToEndCells:{type:Array,value:()=>[]}}}static get observers(){return["__columnRenderingChanged(_columnTree, columnRendering)"]}get _scrollLeft(){return this.$.table.scrollLeft}get _lazyColumns(){return this.columnRendering==="lazy"}ready(){super.ready(),this.scrollTarget=this.$.table,this.$.items.addEventListener("focusin",t=>{let i=t.composedPath(),s=i[i.indexOf(this.$.items)-1];if(s&&!this._isMousedown){let o=this.$.table.clientHeight,n=this.$.header.clientHeight,a=this.$.footer.clientHeight,l=o-n-a,c=s.clientHeight>l?i[0]:s;this.__scrollIntoViewport(c)}}),this.$.table.addEventListener("scroll",()=>this._afterScroll()),this.__overflowController=new Ze(this,this.$.table),this.addController(this.__overflowController)}updated(t){super.updated(t),t.has("dir")&&([this.$.header,this.$.items,this.$.footer,...this._frozenToEndCells].forEach(i=>{i.style.transform=""}),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition())}_scrollToFlatIndex(t){t=Math.min(this._flatSize-1,Math.max(0,t)),this.__virtualizer.scrollToIndex(t);let i=[...this.$.items.children].find(s=>s.index===t);this.__scrollIntoViewport(i)}scrollToColumn(t){if(!this._columnTree){this.__pendingScrollToColumn=t;return}let i=this._getColumnsInOrder(),s;if(typeof t=="number"){if(s=i[t],!s){console.warn(`Column index ${t} is out of bounds`);return}}else if(s=t,!i.includes(s)){console.warn("Column is not a visible column of this grid");return}s.frozen||s.frozenToEnd||(this._scrollHorizontallyToCell(s._headerCell),this.__updateHorizontalScrollPosition(),this.__updateColumnsBodyContentHidden())}__scrollToPendingColumn(){if(this.__pendingScrollToColumn!==void 0){let t=this.__pendingScrollToColumn;delete this.__pendingScrollToColumn,this.scrollToColumn(t)}}__scrollIntoViewport(t){if(!t)return;let i=t.getBoundingClientRect(),s=getComputedStyle(t),o=i.top+parseInt(s.scrollMarginTop||0),n=i.bottom+parseInt(s.scrollMarginBottom||0),a=this.$.footer.getBoundingClientRect().top,l=this.$.header.getBoundingClientRect().bottom;n>a?this.$.table.scrollTop+=n-a:o<l&&(this.$.table.scrollTop-=l-o)}_scheduleScrolling(){this.$.scroller.toggleAttribute("scrolling",!0),this._debounceScrolling=m.debounce(this._debounceScrolling,D.after(Ao.SCROLLING),()=>{this.$.scroller.toggleAttribute("scrolling",!1)})}_afterScroll(){this.__updateHorizontalScrollPosition(),this.hasAttribute("reordering")||this._scheduleScrolling(),this.hasAttribute("navigating")||this._hideTooltip(!0),this._debounceColumnContentVisibility=m.debounce(this._debounceColumnContentVisibility,D.after(Ao.UPDATE_CONTENT_VISIBILITY),()=>{this._lazyColumns&&this.__cachedScrollLeft!==this._scrollLeft&&(this.__cachedScrollLeft=this._scrollLeft,this.__updateColumnsBodyContentHidden())})}__updateColumnsBodyContentHidden(){if(!this._columnTree||!this._areSizerCellsAssigned())return;this.__scrollToPendingColumn();let t=this._getColumnsInOrder(),i=!1;if(t.forEach(s=>{let o=this._lazyColumns&&!this.__isColumnInViewport(s);s._bodyContentHidden!==o&&(i=!0,s._cells.forEach(n=>{if(n!==s._sizerCell){if(o)n.remove();else if(n.__parentRow){let a=[...n.__parentRow.children].find(l=>t.indexOf(l._column)>t.indexOf(s));n.__parentRow.insertBefore(n,a)}}})),s._bodyContentHidden=o}),i&&this._frozenCellsChanged(),this._lazyColumns){let s=[...t].reverse().find(a=>a.frozen),o=this.__getColumnEnd(s),n=t.find(a=>!a.frozen&&!a._bodyContentHidden);this.__lazyColumnsStart=this.__getColumnStart(n)-o,this.$.items.style.setProperty("--_grid-lazy-columns-start",`${this.__lazyColumnsStart}px`),this._resetKeyboardNavigation()}}__getColumnEnd(t){return t?t._sizerCell.offsetLeft+(this.__isRTL?0:t._sizerCell.offsetWidth):this.__isRTL?this.$.table.clientWidth:0}__getColumnStart(t){return t?t._sizerCell.offsetLeft+(this.__isRTL?t._sizerCell.offsetWidth:0):this.__isRTL?this.$.table.clientWidth:0}__isColumnInViewport(t){return t.frozen||t.frozenToEnd?!0:this.__isHorizontallyInViewport(t._sizerCell)}__isHorizontallyInViewport(t){return t.offsetLeft+t.offsetWidth>=this._scrollLeft&&t.offsetLeft<=this._scrollLeft+this.clientWidth}__columnRenderingChanged(t,i){A(this.$.scroller,"column-rendering",i!=="eager"&&i),this.__updateColumnsBodyContentHidden()}_frozenCellsChanged(){this._debouncerCacheElements=m.debounce(this._debouncerCacheElements,k,()=>{Array.from(this.shadowRoot.querySelectorAll('[part~="cell"]')).forEach(t=>{t.style.transform=""}),this._frozenCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen]")),this._frozenToEndCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen-to-end]")),this.__updateHorizontalScrollPosition()}),this._debounceUpdateFrozenColumn()}_debounceUpdateFrozenColumn(){this.__debounceUpdateFrozenColumn=m.debounce(this.__debounceUpdateFrozenColumn,k,()=>this._updateFrozenColumn())}_updateFrozenColumn(){if(!this._columnTree)return;let t=this._columnTree[this._columnTree.length-1].slice(0);t.sort((o,n)=>o._order-n._order);let i,s;for(let o=0;o<t.length;o++){let n=t[o];n._lastFrozen=!1,n._firstFrozenToEnd=!1,s===void 0&&n.frozenToEnd&&!n.hidden&&(s=o),n.frozen&&!n.hidden&&(i=o)}i!==void 0&&(t[i]._lastFrozen=!0),s!==void 0&&(t[s]._firstFrozenToEnd=!0),this.__updateColumnsBodyContentHidden()}__updateHorizontalScrollPosition(){if(!this._columnTree)return;let t=this.$.table.scrollWidth,i=this.$.table.clientWidth,s=Math.max(0,this.$.table.scrollLeft),o=Eo(this.$.table,this.getAttribute("dir")),n=`translate(${-s}px, 0)`;this.$.header.style.transform=n,this.$.footer.style.transform=n,this.$.items.style.transform=n;let a=this.__isRTL?o+i-t:s;this.__horizontalScrollPosition=a;let l=`translate(${a}px, 0)`;this._frozenCells.forEach(y=>{y.style.transform=l});let d=this.__isRTL?o:s+i-t,c=`translate(${d}px, 0)`,h=c;if(this._lazyColumns&&this._areSizerCellsAssigned()){let y=this._getColumnsInOrder(),U=[...y].reverse().find(ce=>!ce.frozenToEnd&&!ce._bodyContentHidden),L=this.__getColumnEnd(U),T=y.find(ce=>ce.frozenToEnd),K=this.__getColumnStart(T);h=`translate(${d+(K-L)+this.__lazyColumnsStart}px, 0)`}this._frozenToEndCells.forEach(y=>{this.$.items.contains(y)?y.style.transform=h:y.style.transform=c});let u=this.shadowRoot.querySelector("[part~='row']:focus");u&&this.__updateRowScrollPositionProperty(u);let p=this.$.header.querySelector("[part~='last-header-row']");p&&this.__updateRowScrollPositionProperty(p);let f=this.$.footer.querySelector("[part~='first-footer-row']");f&&this.__updateRowScrollPositionProperty(f)}__updateRowScrollPositionProperty(t){if(!(t instanceof HTMLTableRowElement))return;let i=`${this.__horizontalScrollPosition}px`;t.style.getPropertyValue("--_grid-horizontal-scroll-position")!==i&&t.style.setProperty("--_grid-horizontal-scroll-position",i)}_areSizerCellsAssigned(){return this._getColumnsInOrder().every(t=>t._sizerCell)}};var Io=r=>class extends r{static get properties(){return{selectedItems:{type:Object,notify:!0,value:()=>[],sync:!0},isItemSelectable:{type:Function},__selectedKeys:{type:Object,computed:"__computeSelectedKeys(itemIdPath, selectedItems)"}}}static get observers(){return["__selectedItemsChanged(itemIdPath, selectedItems, isItemSelectable)"]}_isSelected(t){return this.__selectedKeys.has(this.getItemId(t))}__isItemSelectable(t){return!this.isItemSelectable||!t?!0:this.isItemSelectable(t)}selectItem(t){this._isSelected(t)||(this.selectedItems=[...this.selectedItems,t])}deselectItem(t){this._isSelected(t)&&(this.selectedItems=this.selectedItems.filter(i=>!this._itemsEqual(i,t)))}updated(t){super.updated(t),t.has("isItemSelectable")&&this.dispatchEvent(new CustomEvent("is-item-selectable-changed"))}__selectedItemsChanged(){this._getRenderedRows().forEach(t=>{(t.hasAttribute("selected")!==this._isSelected(t._item)||t.hasAttribute("nonselectable")!==!this.__isItemSelectable(t._item))&&this.__updateRow(t)})}__computeSelectedKeys(t,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}};var Mo="prepend",ko=r=>class extends r{static get properties(){return{multiSort:{type:Boolean,value:!1},multiSortPriority:{type:String,value:()=>Mo},multiSortOnShiftClick:{type:Boolean,value:!1},_sorters:{type:Array,value:()=>[]},_previousSorters:{type:Array,value:()=>[]}}}static setDefaultMultiSortPriority(t){Mo=["append","prepend"].includes(t)?t:"prepend"}ready(){super.ready(),this.addEventListener("sorter-changed",this._onSorterChanged)}_onSorterChanged(t){let i=t.target;t.stopPropagation(),i._grid=this,this.__updateSorter(i,t.detail.shiftClick,t.detail.fromSorterClick),this.__applySorters()}__removeSorters(t){t.length!==0&&(this._sorters=this._sorters.filter(i=>!t.includes(i)),this.__applySorters())}__updateSortOrders(){this._sorters.forEach(i=>{i._order=null});let t=this._getActiveSorters();t.length>1&&t.forEach((i,s)=>{i._order=s})}__updateSorter(t,i,s){if(!t.direction&&!this._sorters.includes(t))return;t._order=null;let o=this._sorters.filter(n=>n!==t);this.multiSort&&(!this.multiSortOnShiftClick||!s)||this.multiSortOnShiftClick&&i?this.multiSortPriority==="append"?this._sorters=[...o,t]:this._sorters=[t,...o]:(t.direction||this.multiSortOnShiftClick)&&(this._sorters=t.direction?[t]:[],o.forEach(n=>{n._order=null,n.direction=null}))}__applySorters(){this.__updateSortOrders(),this.dataProvider&&this.isAttached&&JSON.stringify(this._previousSorters)!==JSON.stringify(this._mapSorters())&&this.__debounceClearCache(),this.__a11yUpdateSorters(),this._previousSorters=this._mapSorters()}_getActiveSorters(){return this._sorters.filter(t=>t.direction&&t.isConnected)}_mapSorters(){return this._getActiveSorters().map(t=>({path:t.path,direction:t.direction}))}};var zo=r=>class extends r{static get properties(){return{cellPartNameGenerator:{type:Function,sync:!0}}}static get observers(){return["__cellPartNameGeneratorChanged(cellPartNameGenerator)"]}__cellPartNameGeneratorChanged(){this.generateCellPartNames()}generateCellPartNames(){B(this.$.items,t=>{t.hidden||this._generateCellPartNames(t,this.__getRowModel(t))})}_generateCellPartNames(t,i){it(t,s=>{if(s.__generatedParts&&s.__generatedParts.forEach(o=>{I(s,o,null)}),this.cellPartNameGenerator&&!t.hasAttribute("loading")){let o=this.cellPartNameGenerator(s._column,i);s.__generatedParts=o&&o.split(" ").filter(n=>n.length>0),s.__generatedParts&&s.__generatedParts.forEach(n=>{I(s,n,!0)})}})}};var Po=r=>class extends to(Js(ro(no(xo(Xs(To(Io(ko(So(Co(Ks(lo(eo(io(ao(so(zo(Ft(wo(r)))))))))))))))))))){static get observers(){return["_columnTreeChanged(_columnTree)","_flatSizeChanged(_flatSize, __virtualizer, _hasData, _columnTree)"]}static get properties(){return{_safari:{type:Boolean,value:ot},_ios:{type:Boolean,value:ct},_android:{type:Boolean,value:Ut},_touchDevice:{type:Boolean,value:Et},allRowsVisible:{type:Boolean,value:!1,reflectToAttribute:!0},isAttached:{value:!1},__hasEmptyStateContent:{type:Boolean,value:!1},__emptyState:{type:Boolean,computed:"__computeEmptyState(_flatSize, __hasEmptyStateContent)"}}}get _firstVisibleIndex(){return this.__getFirstVisibleItem()?.index}get _lastVisibleIndex(){return this.__getLastVisibleItem()?.index}constructor(){super(),this.__onCellMouseEnter=this.__onCellMouseEnter.bind(this),this.__onCellMouseLeave=this.__onCellMouseLeave.bind(this),this.__onCellMouseDown=this.__onCellMouseDown.bind(this),this.__onCellKeyDown=this.__onCellKeyDown.bind(this)}connectedCallback(){super.connectedCallback(),this.isAttached=!0,this.__virtualizer.hostConnected()}disconnectedCallback(){super.disconnectedCallback(),this.isAttached=!1,this._hideTooltip(!0)}__getFirstVisibleItem(){return this._getRenderedRows().find(e=>this._isInViewport(e))}__getLastVisibleItem(){return this._getRenderedRows().reverse().find(e=>this._isInViewport(e))}_isInViewport(e){let t=this.$.table.getBoundingClientRect(),i=e.getBoundingClientRect(),s=this.$.header.getBoundingClientRect().height,o=this.$.footer.getBoundingClientRect().height;return i.bottom>t.top+s&&i.top<t.bottom-o}_getRenderedRows(){return Array.from(this.$.items.children).filter(e=>!e.hidden).sort((e,t)=>e.index-t.index)}_getRowContainingNode(e){return Vt(e)?.parentElement}_isItemAssignedToRow(e,t){let i=this.__getRowModel(t);return this.getItemId(e)===this.getItemId(i.item)}ready(){super.ready(),Fe(this,""),Fe(this.$.scroller,""),this.__virtualizer=new Ve({createElements:e=>this.__createVirtualizerElements(e),updateElement:(e,t)=>{this.__updateVirtualizerElement(e,t)},scrollContainer:this.$.items,scrollTarget:this.$.table,reorderElements:!0,__disableHeightPlaceholder:!0}),this._tooltipController=new F(this),this.addController(this._tooltipController),this._tooltipController.setManual(!0),this.__emptyStateContentObserver=new et(this.$.emptystateslot,({currentNodes:e})=>{this.$.emptystatecell._content=e[0],this.__hasEmptyStateContent=!!this.$.emptystatecell._content})}updated(e){super.updated(e),e.has("__hostVisible")&&!e.get("__hostVisible")&&(this._resetKeyboardNavigation(),requestAnimationFrame(()=>this.__scrollToPendingIndexes())),(e.has("__headerRect")||e.has("__footerRect")||e.has("__itemsRect"))&&setTimeout(()=>this.__updateMinHeight()),e.has("__tableRect")&&(setTimeout(()=>this.__updateColumnsBodyContentHidden()),this.__updateHorizontalScrollPosition())}__getBodyCellCoordinates(e){if(this.$.items.contains(e)&&e.localName==="td")return{item:e.parentElement._item,column:e._column}}__focusBodyCell({item:e,column:t}){let i=this._getRenderedRows().find(o=>o._item===e);(i&&[...i.children].find(o=>o._column===t))?.focus()}_focusFirstVisibleRow(){let e=this.__getFirstVisibleItem();this.__rowFocusMode=!0,e.focus()}_flatSizeChanged(e,t,i,s){if(t&&i&&s){let o=this.shadowRoot.activeElement,n=this.__getBodyCellCoordinates(o),a=t.size||0;t.size=e,t.update(a-1,a-1),e<a&&t.update(e-1,e-1),n&&o.parentElement.hidden&&this.__focusBodyCell(n),this._resetKeyboardNavigation()}}__createVirtualizerElements(e){let t=[];for(let i=0;i<e;i++){let s=document.createElement("tr");s.setAttribute("role","row"),s.setAttribute("tabindex","-1"),I(s,"row",!0),I(s,"body-row",!0),this._columnTree&&this.__initRow(s,this._columnTree[this._columnTree.length-1],"body",!0),t.push(s)}return this._columnTree&&this._columnTree[this._columnTree.length-1].forEach(i=>{i.isConnected&&i._cells&&(i._cells=[...i._cells])}),t}__onCellKeyDown(e){e.currentTarget._column?.__onCellKeyDown?.(e)}__onCellMouseEnter(e){!Ut&&!ct&&!this.$.scroller.hasAttribute("scrolling")&&this._showTooltip(e)}__onCellMouseLeave(){!Ut&&!ct&&this._hideTooltip()}__onCellMouseDown(){!Ut&&!ct&&this._hideTooltip(!0)}_createCell(e,t){let s=`vaadin-grid-cell-content-${this._contentIndex=this._contentIndex+1||0}`,o=document.createElement("vaadin-grid-cell-content");o.setAttribute("slot",s);let n=document.createElement(e);n.id=s.replace("-content-","-"),n.setAttribute("role",e==="td"?"gridcell":"columnheader"),n.addEventListener("mouseenter",this.__onCellMouseEnter),n.addEventListener("mouseleave",this.__onCellMouseLeave),n.addEventListener("mousedown",this.__onCellMouseDown),n.addEventListener("keydown",this.__onCellKeyDown);let a=document.createElement("slot");if(a.setAttribute("name",s),t?._focusButtonMode){let l=document.createElement("div");l.setAttribute("role","button"),l.setAttribute("tabindex","-1"),n.appendChild(l),n._focusButton=l,n.focus=function(d){n._focusButton.focus(d)},l.appendChild(a)}else n.setAttribute("tabindex","-1"),n.appendChild(a);return n._content=o,n}__initRow(e,t,i="body",s=!1){let o=document.createDocumentFragment();it(e,n=>{n._vacant=!0}),e.innerHTML="",i==="body"&&(e.__cells=[],e.__detailsCell=null),t.filter(n=>!n.hidden).toSorted((n,a)=>n._order-a._order).forEach((n,a,l)=>{let d;if(i==="body"){n._cells||(n._cells=[]),d=n._cells.find(h=>h._vacant),d||(d=this._createCell("td",n),n._cells.push(d)),I(d,"cell",!0),I(d,"body-cell",!0),d.__parentRow=e,e.__cells.push(d);let c=e===this.$.sizer;if((!n._bodyContentHidden||c)&&e.appendChild(d),c&&(n._sizerCell=d),a===l.length-1&&this.rowDetailsRenderer){this._detailsCells||(this._detailsCells=[]);let h=this._detailsCells.find(u=>u._vacant)||this._createCell("td");this._detailsCells.indexOf(h)===-1&&this._detailsCells.push(h),h._content.parentElement||o.appendChild(h._content),this._configureDetailsCell(h),h.__parentRow=e,e.appendChild(h),e.__detailsCell=h,this.__a11ySetRowDetailsCell(e,h),h._vacant=!1}s||(n._cells=[...n._cells])}d._content.parentElement||o.appendChild(d._content),d._vacant=!1,d._column=n}),this.appendChild(o),this._updateFirstAndLastColumnForRow(e)}__updateVirtualizerElement(e,t){this._preventScrollerRotatingCellFocus(e,t),this._columnTree&&(e.index=t,this.__ensureRowItem(e),this.__ensureRowHierarchy(e),this.__updateRow(e))}_columnTreeChanged(e){this._renderColumnTree(e),this.__updateColumnsBodyContentHidden()}__updateRowOrderParts(e){lt(e,{first:e.index===0,last:e.index===this._flatSize-1,odd:e.index%2!==0,even:e.index%2===0})}__updateRowStateParts(e,{item:t,expanded:i,selected:s,detailsOpened:o}){lt(e,{expanded:i,collapsed:this.__isRowExpandable(e),selected:s,nonselectable:this.__isItemSelectable(t)===!1,"details-opened":o})}__computeEmptyState(e,t){return e===0&&t}_renderColumnTree(e){this._debouncerHiddenChanged?.cancel(),B(this.$.items,t=>{this.__initRow(t,e[e.length-1],"body",!0),this.__updateRow(t)}),this.__renderHeaderFooter(),this.__initRow(this.$.sizer,e[e.length-1]),this._resizeHandler(),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows(),this.__updateHeaderAndFooter()}__updateRowLoading(e,t){let i=j(e);Jt(e,"loading",t),Qt(i,"loading-row-cell",t),t&&this._generateCellPartNames(e)}__updateRow(e){this.__a11yUpdateRowRowindex(e),this.__updateRowOrderParts(e);let t=this.__getRowItem(e);if(t)this.__updateRowLoading(e,!1);else{this.__updateRowLoading(e,!0);return}e._item=t;let i=this.__getRowModel(e);this._toggleDetailsCell(e,i.detailsOpened),this.__a11yUpdateRowLevel(e,i.level),this.__a11yUpdateRowSelected(e,i.selected),this.__updateRowStateParts(e,i),this._generateCellPartNames(e,i),this._filterDragAndDrop(e,i),this.__updateDragSourceParts(e,i),B(e,s=>{if(!(s._column&&!s._column.isConnected)&&s._renderer){let o=s._column||this;s._renderer.call(o,s._content,o,i)}}),this._updateDetailsCellHeight(e),this.__a11yUpdateRowExpanded(e,i.expanded)}_resizeHandler(){this._updateDetailsCellHeights(),this.__updateHorizontalScrollPosition()}__getRowModel(e){return{index:e.index,item:e._item,level:this.__getRowLevel(e),expanded:this._isExpanded(e._item),selected:this._isSelected(e._item),hasChildren:this._hasChildren(e._item),detailsOpened:!!this.rowDetailsRenderer&&this._isDetailsOpened(e._item)}}_showTooltip(e){if(this._tooltipController.node?.isConnected){let i=e.target;this._tooltipController.setTarget(i),this._tooltipController.setContext(this.getEventContext(e)),this._tooltipController.open({focus:e.type==="focusin",hover:e.type==="mouseenter"})}}_hideTooltip(e){this._tooltipController.close(e)}requestContentUpdate(){this.__updateHeaderAndFooter(),this.__updateVisibleRows()}__updateHeaderAndFooter(){(this._columnTree||[]).forEach(e=>{e.forEach(t=>{t._renderHeaderAndFooter&&t._renderHeaderAndFooter()})})}__updateVisibleRows(e,t){this.__virtualizer?.update(e,t)}__updateMinHeight(){let t=this.$.header.clientHeight,i=this.$.footer.clientHeight,s=this.$.table.offsetHeight-this.$.table.clientHeight,o=t+36+i+s;this.__minHeightStyleSheet||(this.__minHeightStyleSheet=new CSSStyleSheet,this.shadowRoot.adoptedStyleSheets.push(this.__minHeightStyleSheet)),this.__minHeightStyleSheet.replaceSync(`:host { --_grid-min-height: ${o}px; }`)}};var Ma={selectAll:"Select All",selectAllUnavailable:"Select All unavailable",selectRow:"Select Row {rowHeader}",sorter:"Sort by {column}"},xr=class extends Po(zt(z(S(C(w(b)))))){static get is(){return"vaadin-grid"}static get styles(){return[Us,Nt]}static get defaultI18n(){return Ma}get i18n(){return super.i18n}set i18n(e){super.i18n=e}render(){return g`
      <div
        id="scroller"
        ?safari="${this._safari}"
        ?ios="${this._ios}"
        ?loading="${this.loading}"
        ?column-reordering-allowed="${this.columnReorderingAllowed}"
        ?empty-state="${this.__emptyState}"
      >
        <table
          id="table"
          role="treegrid"
          aria-multiselectable="true"
          tabindex="0"
          aria-label="${M(this.accessibleName)}"
        >
          <caption id="sizer" part="row"></caption>
          <thead id="header" role="rowgroup"></thead>
          <tbody id="items" role="rowgroup"></tbody>
          <tbody id="emptystatebody">
            <tr id="emptystaterow">
              <td part="empty-state" class="empty-state" id="emptystatecell" tabindex="0">
                <slot name="empty-state" id="emptystateslot"></slot>
              </td>
            </tr>
          </tbody>
          <tfoot id="footer" role="rowgroup"></tfoot>
        </table>

        <div part="reorder-ghost" class="reorder-ghost"></div>
      </div>

      <slot name="tooltip"></slot>

      <div id="focusexit" tabindex="0"></div>
    `}};x(xr);var St=class extends R{constructor(e){if(super(e),this.it=v,e.type!==H.CHILD)throw Error(this.constructor.directiveName+"() can only be used in child bindings")}render(e){if(e===v||e==null)return this._t=void 0,this.it=e;if(e===P)return e;if(typeof e!="string")throw Error(this.constructor.directiveName+"() called with a non-string value");if(e===this.it)return this._t;this.it=e;let t=[e];return t.raw=t,this._t={_$litType$:this.constructor.resultType,strings:t,values:[]}}};St.directiveName="unsafeHTML",St.resultType=1;var _m=$(St);var le=class extends St{};le.directiveName="unsafeSVG",le.resultType=2;var Cr=$(le);function wr(r){let e=v;if(r){let t=r.cloneNode(!0);t.removeAttribute("id"),e=wi`${Cr(t.outerHTML)}`}return e}function ka(r){return ie(r,uo.SVG)||r===v}function $o(r){let e=r==null||r===""?v:r;return ka(e)||(console.error("[vaadin-icon] Invalid svg passed, please use Lit svg literal."),e=v),e}function Ro(r){return wi`${Cr(r)}`}var de={},Oo=new Set;function Qe(r,e){return(r||"").replace(`${e}:`,"")}function Do(r){return r?r.split(":")[0]||"vaadin":void 0}function za(r,e,t){let s=(r.children.length===1&&r.firstElementChild.localName==="use"?r.firstElementChild:null)?.getAttribute("href");return s?.startsWith("#")?e[Qe(s.slice(1),t)]:null}function Fo(r,e){let t=[...r.querySelectorAll("[id]")],i=t.reduce((o,n)=>{let a=Qe(n.id,e);return o[a]=n,o},{}),s={...i};t.forEach(o=>{let n=za(o,s,e);n&&(i[Qe(o.id,e)]=n)}),r._icons=i}var Lo=r=>class extends r{static get observedAttributes(){return["name","size"]}static get attachedIcons(){return Oo}static getIconset(e){return de[e]}static getIconSvg(e,t){let i=t||Do(e),s=this.getIconset(i);if(!e||!s)return{svg:wr(null)};let o=Qe(e,i),n=s._icons[o];return{preserveAspectRatio:n?n.getAttribute("preserveAspectRatio"):null,svg:wr(n),size:s.size,viewBox:n?n.getAttribute("viewBox"):null}}static register(e,t,i){if(!de[e]){let s=document.createElement("vaadin-iconset");s.appendChild(i.content.cloneNode(!0)),de[e]=s,Fo(s,e),s.size=t,s.name=e}}get name(){return this.__name}set name(e){let t=this.__name;this.__name=e,this.__nameChanged(e,t)}get size(){return this.__size??24}set size(e){this.__size=e}connectedCallback(){["name","size"].forEach(e=>{if(this.hasOwnProperty(e)){let t=this[e];delete this[e],this[e]=t}}),this.style.display="none"}attributeChangedCallback(e,t,i){e==="name"?this.name=i:e==="size"&&(this.size=i==null?null:Number(i))}__updateIcons(e){Oo.forEach(t=>{e===Do(t.icon)&&t._applyIcon()})}__nameChanged(e,t){t&&delete de[t],e&&(de[e]=this,Fo(this,e),this.__updateIcons(e))}};var he=class extends Lo(HTMLElement){static get is(){return"vaadin-iconset"}};x(he);var No=_`
  :host {
    display: inline-flex;
    justify-content: center !important;
    align-items: center !important;
    font-size: inherit !important;
    box-sizing: border-box;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    flex: none;
    color: var(--vaadin-icon-color, currentColor);
    fill: currentColor;
    container-type: size;
  }

  :host::after,
  :host::before {
    line-height: 1;
    font-size: var(--vaadin-icon-visual-size, 100cqh);
    -webkit-font-smoothing: antialiased;
    text-rendering: optimizeLegibility;
    -moz-osx-font-smoothing: grayscale;
  }

  :host([hidden]) {
    display: none !important;
  }

  svg {
    display: block;
    width: var(--vaadin-icon-visual-size, 100%);
    height: var(--vaadin-icon-visual-size, 100%);
    /* prevent overflowing icon from clipping, see https://github.com/vaadin/flow-components/issues/5872 */
    overflow: visible;

    @container style(--vaadin-icon-stroke-width) {
      stroke-width: var(--vaadin-icon-stroke-width);
    }
  }

  :host(:is([icon-class], [font-icon-content])) svg {
    display: none;
  }

  :host([font-icon-content])::before {
    content: attr(font-icon-content);
  }

  .baseline {
    order: -1;
  }

  .baseline::before {
    content: '\\2003' / '';
    display: inline-block;
    width: 0;
  }

  :host(:is([icon-class], [font-family])) .baseline {
    font-family: var(--vaadin-icon-baseline-font-family, inherit);
  }
`;var Je=new ResizeObserver(r=>{setTimeout(()=>{r.forEach(e=>{e.target.isConnected&&(e.target.resizables?e.target.resizables.forEach(t=>{t._onResize(e.contentRect)}):e.target._onResize(e.contentRect))})})}),Pa=r=>class extends r{get _observeParent(){return!1}connectedCallback(){if(super.connectedCallback(),Je.observe(this),this._observeParent){let t=this.parentNode instanceof ShadowRoot?this.parentNode.host:this.parentNode;t.resizables||(t.resizables=new Set,Je.observe(t)),t.resizables.add(this),this.__parent=t}}disconnectedCallback(){super.disconnectedCallback(),Je.unobserve(this);let t=this.__parent;if(this._observeParent&&t){let i=t.resizables;i&&(i.delete(this),i.size===0&&Je.unobserve(t)),this.__parent=null}}_onResize(t){}},Bo=E(Pa);function $a(){let r=document.createElement("style");r.textContent=`
    .vaadin-icon-test-element {
      container-type: size;
      height: 2px;
      visibility: hidden;
      position: fixed;
    }

    .vaadin-icon-test-element::before {
      content: '';
      display: block;
      height: 100cqh;
    `;let e=document.createElement("div");e.classList.add("vaadin-icon-test-element");let t=document.createElement("div");t.attachShadow({mode:"open"}),t.shadowRoot.innerHTML="<slot></slot>",t.append(e.cloneNode()),document.body.append(r,e,t);let i=[...document.querySelectorAll(".vaadin-icon-test-element")].find(s=>getComputedStyle(s,"::before").height!=="2px");return r.remove(),e.remove(),t.remove(),!i}function Ho(){return CSS.supports("container-type: inline-size")?ot?!$a():!1:!0}var Ra=Ho(),Vo=r=>Ra?class extends Bo(r){static get styles(){return _`
            :host::after,
            :host::before {
              font-size: var(--vaadin-icon-visual-size, var(--_vaadin-font-icon-size));
            }
          `}updated(e){super.updated(e),(e.has("char")||e.has("iconClass")||e.has("ligature"))&&this.__updateFontIconSize()}_onResize(){this.__updateFontIconSize()}__updateFontIconSize(){if(this.char||this.iconClass||this.ligature){let{paddingTop:e,paddingBottom:t,height:i}=getComputedStyle(this),s=parseFloat(i)-parseFloat(e)-parseFloat(t);this.style.setProperty("--_vaadin-font-icon-size",`${s}px`)}}}:r;var Sr=new Map,Er=customElements.get("vaadin-iconset"),jo=r=>class extends Vo(r){static get properties(){return{icon:{type:String,reflectToAttribute:!0,observer:"__iconChanged",sync:!0},svg:{type:Object,sync:!0},src:{type:String,sync:!0},symbol:{type:String,sync:!0},iconClass:{type:String,reflectToAttribute:!0,sync:!0},char:{type:String,sync:!0},ligature:{type:String,sync:!0},fontFamily:{type:String,observer:"__fontFamilyChanged",sync:!0},size:{type:Number,value:24,sync:!0},__preserveAspectRatio:String,__useRef:String,__viewBox:String,__fill:String,__stroke:String,__strokeWidth:String,__strokeLinecap:String,__strokeLinejoin:String}}static get observers(){return["__fontChanged(iconClass, char, ligature)","__srcChanged(src, symbol)"]}static get observedAttributes(){return[...super.observedAttributes,"class"]}constructor(){super(),this.__fetch=fetch.bind(window)}get __iconClasses(){return this.iconClass?this.iconClass.split(" "):[]}ready(){super.ready(),this._tooltipController=new F(this),this.addController(this._tooltipController)}connectedCallback(){super.connectedCallback(),Er.attachedIcons.add(this)}disconnectedCallback(){super.disconnectedCallback(),Er.attachedIcons.delete(this)}_applyIcon(){let{preserveAspectRatio:e,svg:t,size:i,viewBox:s}=Er.getIconSvg(this.icon);s&&(this.__viewBox=s),e&&(this.__preserveAspectRatio=e),i&&i!==this.size&&(this.size=i),this.svg=t}__iconChanged(e){e?this._applyIcon():this.svg=null}async __srcChanged(e,t){if(!e){this.svg=null;return}if(this.icon="",!e.startsWith("data:")&&(t||e.includes("#"))){let[i,s]=e.split("#");this.__useRef=`${i}#${t||s}`}else try{Sr.has(e)||Sr.set(e,this.__fetch(e,{mode:"cors"}).then(n=>{if(!n.ok)throw new Error("Error loading icon");return n.text()}));let i=await Sr.get(e);r.__domParser||(r.__domParser=new DOMParser);let o=r.__domParser.parseFromString(i,"text/html").querySelector("svg");if(!o)throw new Error(`SVG element not found on path: ${e}`);this.svg=Ro(o.innerHTML),t&&(this.__useRef=`#${t}`),this.__viewBox=o.getAttribute("viewBox"),this.__fill=o.getAttribute("fill"),this.__stroke=o.getAttribute("stroke"),this.__strokeWidth=o.getAttribute("stroke-width"),this.__strokeLinecap=o.getAttribute("stroke-linecap"),this.__strokeLinejoin=o.getAttribute("stroke-linejoin")}catch(i){console.error(i),this.svg=null}}__fontChanged(e,t,i){this.classList.remove(...this.__addedIconClasses||[]),e&&(this.__addedIconClasses=[...this.__iconClasses],this.classList.add(...this.__addedIconClasses));let s=i;t&&(s=t.length>1?String.fromCodePoint(parseInt(t,16)):t),A(this,"font-icon-content",s),(e||t||i)&&!this.icon&&(this.icon="")}attributeChangedCallback(e,t,i){super.attributeChangedCallback(e,t,i),e==="class"&&this.__iconClasses.some(s=>!this.classList.contains(s))&&this.classList.add(...this.__iconClasses)}__fontFamilyChanged(e){this.style.fontFamily=`'${e}'`}};var Ar=class extends jo(z(S(C(w(b))))){static get is(){return"vaadin-icon"}static get styles(){return[No,super.styles].filter(Boolean)}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return g`
      <span class="baseline"></span>
      <svg
        version="1.1"
        xmlns="http://www.w3.org/2000/svg"
        xmlns:xlink="http://www.w3.org/1999/xlink"
        viewBox="${this.__viewBox||`0 0 ${this.size} ${this.size}`}"
        preserveAspectRatio="${this.__preserveAspectRatio||"xMidYMid meet"}"
        fill="${M(this.__fill)}"
        stroke="${M(this.__stroke)}"
        stroke-width="${M(this.__strokeWidth)}"
        stroke-linecap="${M(this.__strokeLinecap)}"
        stroke-linejoin="${M(this.__strokeLinejoin)}"
        aria-hidden="true"
      >
        <g id="svg-group">${$o(this.svg)}</g>
        <g id="use-group" visibility="${this.__useRef?"visible":"hidden"}">
          <use href="${M(this.__useRef)}" />
        </g>
      </svg>

      <slot name="tooltip"></slot>
    `}};x(Ar);function Oa(r,e){return[...e.entries()].every(([t,i])=>r.getAll(t).includes(i))}function Tr(r,e,t={matchNested:!1}){let i=document.baseURI,s=new URL(r,i),o=new URL(e,i),n=s.origin===o.origin,a=t.matchNested?s.pathname===o.pathname||s.pathname.startsWith(`${o.pathname}/`):s.pathname===o.pathname;return n&&a&&Oa(s.searchParams,o.searchParams)}var Ir={get pathname(){return document.location.pathname},get search(){return document.location.search}};var ti=_`
  :host {
    display: flex;
    flex-direction: column;
    min-width: 0;
    max-width: 100%;
    gap: var(--vaadin-side-nav-items-gap, var(--vaadin-gap-s));
    cursor: default;
    -webkit-tap-highlight-color: transparent;
  }

  :host([hidden]),
  [hidden] {
    display: none !important;
  }

  button {
    appearance: none;
    margin: 0;
    padding: 0;
    border: 0;
    background: transparent;
    color: inherit;
    font: inherit;
    text-align: inherit;
    cursor: var(--vaadin-clickable-cursor);
    flex: none;
  }

  [part='toggle-button'] {
    border-radius: var(--vaadin-side-nav-item-border-radius, var(--vaadin-radius-s));
    color: var(--vaadin-text-color-secondary);
  }

  [part='toggle-button']::before {
    content: '';
    display: block;
    background: currentColor;
    mask: var(--_vaadin-icon-chevron-down) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    rotate: -90deg;
  }

  :host([dir='rtl']) [part='toggle-button']::before {
    scale: -1;
  }

  :host(:is(vaadin-side-nav-item[expanded], vaadin-side-nav:not([collapsed]))) [part='toggle-button'] {
    rotate: 90deg;
  }

  :host([dir='rtl']:is(vaadin-side-nav-item[expanded], vaadin-side-nav:not([collapsed]))) [part='toggle-button'] {
    rotate: -90deg;
  }

  @media (prefers-reduced-motion: no-preference) {
    [part='toggle-button'] {
      transition: rotate 150ms;
    }
  }

  :host([disabled]) [part='toggle-button'] {
    opacity: 0.5;
  }

  [part='children'] {
    padding: 0;
    margin: 0;
    list-style-type: none;
    display: flex;
    flex-direction: column;
    gap: var(--vaadin-side-nav-items-gap, var(--vaadin-gap-s));
  }

  [part='children'] slot {
    --_icon-indent-2: var(--_icon-indent);
  }

  :focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  @media (forced-colors: active) {
    [part='toggle-button']::before {
      background: CanvasText;
    }
  }
`;var Da=_`
  [part='content'] {
    display: flex;
    align-items: center;
    min-width: 0;
    max-width: 100%;
    padding: var(
      --vaadin-side-nav-item-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    --_gap: var(--vaadin-side-nav-item-gap, var(--vaadin-gap-s));
    gap: var(--_gap);
    font-size: var(--vaadin-side-nav-item-font-size, 1em);
    font-weight: var(--vaadin-side-nav-item-font-weight, 500);
    line-height: var(--vaadin-side-nav-item-line-height, inherit);
    color: var(--vaadin-side-nav-item-text-color, var(--vaadin-text-color-secondary));
    background: var(--vaadin-side-nav-item-background, transparent);
    background-origin: border-box;
    border: var(--vaadin-side-nav-item-border-width, 0) solid var(--vaadin-side-nav-item-border-color, transparent);
    border-radius: var(--vaadin-side-nav-item-border-radius, var(--vaadin-radius-m));
    cursor: var(--vaadin-clickable-cursor);
    touch-action: manipulation;
    contain: layout;
  }

  :host([current]) [part='content'] {
    --vaadin-side-nav-item-background: var(--vaadin-background-container);
    --vaadin-side-nav-item-text-color: var(--vaadin-text-color);
  }

  :host([disabled]) {
    --vaadin-clickable-cursor: var(--vaadin-disabled-cursor);
  }

  :host([disabled]) [part='content'] {
    --vaadin-side-nav-item-text-color: var(--vaadin-text-color-disabled);
  }

  :host(:not([has-children])) {
    gap: 0;
  }

  [part='link'] {
    flex: auto;
    min-width: 0;
    display: flex;
    align-items: center;
    gap: inherit;
    text-decoration: none;
    color: inherit;
    outline: 0;
  }

  :host(:not([has-children])) [part='toggle-button'] {
    display: none !important;
  }

  slot:not([name]) {
    display: block;
    flex: auto;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    /* Don't clip ascenders or descenders */
    padding-block: 0.25em;
    margin-block: -0.25em;
  }

  slot:is([name='prefix'], [name='suffix'])::slotted(*) {
    flex: none;
  }

  [part='content']:not(:has([href])):has([part='toggle-button']:focus-visible),
  [part='content']:has(:not([part='toggle-button']):focus-visible),
  [part='content']:has([href]) [part='toggle-button']:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  [part='content']:not(:has([href])) [part='toggle-button']:focus-visible {
    outline: 0;
  }

  /* Hierarchy indentation */
  [part='content']::before {
    content: '';
    width: calc(
      var(--vaadin-side-nav-child-indent, 1em) * var(--_level, 0) + var(--_icon-indent, 0) *
        (var(--vaadin-icon-size, 1lh) + var(--_gap))
    );
    flex: none;
    margin-inline-start: calc(var(--_gap) * -1);
  }

  [part='children'] {
    --_level: calc(var(--_level-2, 0) + 1);
  }

  [part='children'] ::slotted(*) {
    --_level-2: var(--_level);
  }

  @media (forced-colors: active) {
    [part='content'] {
      border: 1px solid Canvas !important;
    }

    :host([current]) [part='content'] {
      color: Highlight !important;
      border-color: Highlight !important;
    }

    :host([disabled]) [part='content'] {
      --vaadin-side-nav-item-text-color: GrayText !important;
    }

    :host([disabled]) [part='toggle-button']::before {
      background: GrayText !important;
    }
  }
`,Uo=[ti,Nt,Da];var Fa={toggle:"Toggle child items"},Mr=class extends G{constructor(e,t){super(e,t,null,{observe:!0,multiple:!0})}initAddedNode(){this.host.requestUpdate()}teardownNode(){this.host.requestUpdate()}},ei=r=>class extends zt(r){static get properties(){return{_itemsCount:{type:Number,value:0}}}static get defaultI18n(){return Fa}constructor(){super(),this._childrenController=new Mr(this,this._itemsSlotName)}get i18n(){return super.i18n}set i18n(t){super.i18n=t}get _items(){return this._childrenController.nodes}get _itemsSlotName(){return"children"}firstUpdated(){super.firstUpdated(),this.addController(this._childrenController)}willUpdate(t){super.willUpdate(t),this._itemsCount=this._items.length}updated(t){super.updated(t),t.has("_itemsCount")&&this.toggleAttribute("has-children",this._itemsCount>0),(t.has("_itemsCount")||t.has("__effectiveI18n"))&&this._items.forEach(i=>{i.i18n=this.__effectiveI18n})}};var kr=class r extends ei(Rt(z(S(C(w(b)))))){static get is(){return"vaadin-side-nav-item"}static get properties(){return{path:{type:String},pathAliases:{type:Array,value:()=>[]},expanded:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},matchNested:{type:Boolean,value:!1},current:{type:Boolean,value:!1,readOnly:!0,reflectToAttribute:!0},target:{type:String},routerIgnore:{type:Boolean,value:!1},__tooltipText:{type:String}}}static get styles(){return Uo}constructor(){super(),this.__boundUpdateCurrent=this.__updateCurrent.bind(this)}get _button(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","listitem")}updated(e){super.updated(e),(e.has("path")||e.has("pathAliases")||e.has("matchNested"))&&this.__updateCurrent(),(e.has("disabled")||e.has("_itemsCount"))&&this._items.forEach(t=>{t.disabled=this.disabled})}connectedCallback(){super.connectedCallback(),this.__updateCurrent(),window.addEventListener("popstate",this.__boundUpdateCurrent),window.addEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.addEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}disconnectedCallback(){super.disconnectedCallback(),window.removeEventListener("popstate",this.__boundUpdateCurrent),window.removeEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.removeEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}render(){return g`
      <div id="content" part="content" @click="${this._onContentClick}">
        <a
          id="link"
          ?disabled="${this.disabled}"
          tabindex="${this.disabled||this.path==null?"-1":"0"}"
          href="${M(this.disabled?null:this.path)}"
          target="${M(this.target)}"
          ?router-ignore="${this.routerIgnore}"
          part="link"
          aria-current="${this.current?"page":"false"}"
        >
          <slot name="prefix"></slot>
          <slot></slot>
          <div class="sr-only">${this.__tooltipText}</div>
          <slot name="suffix"></slot>
        </a>
        <button
          part="toggle-button"
          ?disabled="${this.disabled}"
          @click="${this._onButtonClick}"
          aria-controls="children"
          aria-expanded="${this.expanded}"
          aria-labelledby="link i18n"
        ></button>
      </div>
      <ul
        id="children"
        part="children"
        role="list"
        ?hidden="${!this.expanded}"
        aria-hidden="${this.expanded?"false":"true"}"
      >
        <slot name="children"></slot>
      </ul>
      <div hidden id="i18n">${this.__effectiveI18n.toggle}</div>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this._tooltipController=new F(this),this._tooltipController.setTarget(this.$.content),this._tooltipController.setAriaTarget(null),this._tooltipController.addEventListener("tooltip-changed",e=>{let{node:t}=e.detail;t?(this.__tooltipText=t.textContent.trim(),t.setAttribute("aria-hidden","true")):this.__tooltipText=""}),this.addController(this._tooltipController)}_onButtonClick(e){e.stopPropagation(),this.__toggleExpanded()}_onContentClick(e){this.path!=null&&!e.composedPath().find(t=>t===this.$.link)?this.$.link.click():this.path==null&&this.hasAttribute("has-children")&&!this.disabled&&this.__toggleExpanded()}__toggleExpanded(){this.expanded=!this.expanded}__updateCurrent(){this._setCurrent(this.__isCurrent()),this.current&&(this.__expandParentItems(),this.expanded=this._items.length>0)}__expandParentItems(){if(this.closest("vaadin-side-nav")?.noAutoExpand)return;let t=this.__getParentItem();t&&(t.__expandParentItems(),t.expanded=!0)}__getParentItem(){return this.parentElement instanceof r?this.parentElement:null}__isCurrent(){if(this.path==null)return!1;let e=`${Ir.pathname}${Ir.search}`,t={matchNested:this.matchNested};return Tr(e,this.path,t)||this.pathAliases.some(i=>Tr(e,i,t))}};x(kr);var zr=new WeakMap;function La(r){return zr.has(r)||zr.set(r,new Set),zr.get(r)}function Na(r,e){let t=document.createElement("style");t.textContent=r,e===document?document.head.appendChild(t):e.insertBefore(t,e.firstChild)}var Ba=r=>class extends r{get slotStyles(){return[]}connectedCallback(){super.connectedCallback(),this.__applySlotStyles()}__applySlotStyles(){let t=this.getRootNode(),i=La(t);this.slotStyles.forEach(s=>{i.has(s)||(Na(s,t),i.add(s))})}},ii=E(Ba);var Ha=_`
  :host {
    white-space: nowrap;
    touch-action: manipulation;
  }

  [part='label'] {
    align-self: start;
    display: flex;
    align-items: center;
    justify-content: start;
    gap: var(--vaadin-side-nav-item-gap, var(--vaadin-gap-s));
    padding: var(
      --vaadin-side-nav-item-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    font-size: var(--vaadin-side-nav-label-font-size, max(11px, 0.875em));
    font-weight: var(--vaadin-side-nav-label-font-weight, 500);
    color: var(--vaadin-side-nav-label-color, var(--vaadin-text-color-secondary));
    line-height: var(--vaadin-side-nav-label-line-height, inherit);
    border-radius: var(--vaadin-side-nav-item-border-radius, var(--vaadin-radius-m));
    touch-action: manipulation;
    min-width: 0;
    max-width: 100%;
  }

  ::slotted([slot='label']) {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    margin: 0;
  }
`,Wo=[ti,Ha],qo=_`
  :where(vaadin-side-nav:has(> vaadin-side-nav-item > vaadin-icon[slot='prefix']))::part(children),
  :where(vaadin-side-nav-item:has(> vaadin-side-nav-item[slot='children'] > vaadin-icon[slot='prefix']))::part(
    children
  ) {
    --_icon-indent: calc(var(--_icon-indent-2, 0) + 1);
  }

  :where(vaadin-side-nav-item:has(> vaadin-icon[slot='prefix']))::part(content) {
    --_icon-indent: calc(var(--_icon-indent-2) - 1);
  }

  :where(
    vaadin-side-nav-item:has(> vaadin-icon[slot='prefix']):has(> vaadin-side-nav-item > vaadin-icon[slot='prefix'])
  )::part(children) {
    --_level: var(--_level-2, 0);
  }

  vaadin-side-nav:not(:has([slot='label']))::part(label) {
    display: none;
  }
`;var Pr=class extends ei(ii(Dt(z(S(C(w(b))))))){static get is(){return"vaadin-side-nav"}static get shadowRootOptions(){return{...b.shadowRootOptions,delegatesFocus:!0}}static get properties(){return{collapsible:{type:Boolean,value:!1,reflectToAttribute:!0},collapsed:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},onNavigate:{attribute:!1},location:{observer:"__locationChanged"},noAutoExpand:{type:Boolean,reflectToAttribute:!0,value:!1}}}static get styles(){return Wo}get slotStyles(){return[qo]}constructor(){super(),this._labelId=`side-nav-label-${Bt()}`,this.addEventListener("click",this.__onClick)}get _itemsSlotName(){return""}get focusElement(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","navigation")}render(){return g`
      ${this.collapsible?g`
              <button
                part="label"
                @click="${this._onLabelClick}"
                aria-expanded="${!this.collapsed}"
                aria-controls="children"
              >
                <slot name="label" @slotchange="${this._onLabelSlotChange}"></slot>
                <span part="toggle-button" aria-hidden="true"></span>
              </button>
            `:g`
              <div part="label">
                <slot name="label" @slotchange="${this._onLabelSlotChange}"></slot>
              </div>
            `}
      <ul
        id="children"
        role="list"
        part="children"
        ?hidden="${this.collapsed}"
        aria-hidden="${this.collapsed?"true":"false"}"
      >
        <slot></slot>
      </ul>
    `}_shouldSetFocus(e){return e.composedPath()[0]===this.focusElement}_onLabelClick(){this.collapsible&&this.__toggleCollapsed()}_onLabelSlotChange(){let e=this.querySelector('[slot="label"]');e?(e.id||(e.id=this._labelId),this.setAttribute("aria-labelledby",e.id)):this.removeAttribute("aria-labelledby")}__locationChanged(){window.dispatchEvent(new CustomEvent("side-nav-location-changed"))}__toggleCollapsed(){this.collapsed=!this.collapsed}__onClick(e){if(!this.onNavigate||e.metaKey||e.shiftKey)return;let i=e.composedPath(),s=i.find(l=>l.localName&&l.localName.includes("side-nav-item")),o=i.find(l=>l instanceof HTMLAnchorElement);if(!s||!s.shadowRoot.contains(o)||!(o.href&&o.href.startsWith(location.origin))||s.target==="_blank"||s.routerIgnore)return;this.onNavigate({path:s.path,target:s.target,current:s.current,expanded:s.expanded,pathAliases:s.pathAliases,originalEvent:e})!==!1&&e.preventDefault()}};x(Pr);var Go=_`
  :host {
    display: flex;
    align-items: center;
    --_radius: var(--vaadin-input-field-border-radius, var(--vaadin-radius-m));
    border-radius:
      /* See https://developer.mozilla.org/en-US/docs/Web/CSS/border-radius */
      var(--vaadin-input-field-top-start-radius, var(--_radius))
      var(--vaadin-input-field-top-end-radius, var(--_radius))
      var(--vaadin-input-field-bottom-end-radius, var(--_radius))
      var(--vaadin-input-field-bottom-start-radius, var(--_radius));
    border: var(--vaadin-input-field-border-width, 1px) solid
      var(--vaadin-input-field-border-color, var(--vaadin-border-color));
    box-sizing: border-box;
    cursor: text;
    padding: var(
      --vaadin-input-field-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    gap: var(--vaadin-input-field-gap, var(--vaadin-gap-s));
    background: var(--vaadin-input-field-background, var(--vaadin-background-color));
    color: var(--vaadin-input-field-value-color, var(--vaadin-text-color));
    font-size: var(--vaadin-input-field-value-font-size, inherit);
    line-height: var(--vaadin-input-field-value-line-height, inherit);
    font-weight: var(--vaadin-input-field-value-font-weight, 400);
  }

  :host([dir='rtl']) {
    --_radius: var(--vaadin-input-field-border-radius, var(--vaadin-radius-m));
    border-radius:
      /* Don't use logical props, see https://github.com/vaadin/vaadin-time-picker/issues/145 */
      var(--vaadin-input-field-top-end-radius, var(--_radius))
      var(--vaadin-input-field-top-start-radius, var(--_radius))
      var(--vaadin-input-field-bottom-start-radius, var(--_radius))
      var(--vaadin-input-field-bottom-end-radius, var(--_radius));
  }

  :host([hidden]) {
    display: none !important;
  }

  /* Reset the native input styles */
  ::slotted(:is(input, textarea)) {
    appearance: none;
    align-self: stretch;
    box-sizing: border-box;
    flex: auto;
    white-space: nowrap;
    overflow: hidden;
    width: 100%;
    height: auto;
    outline: none;
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 0;
    min-width: 0;
    font: inherit;
    font-size: 1em;
    color: inherit;
    background: transparent;
    cursor: inherit;
    text-align: inherit;
    caret-color: var(--vaadin-input-field-value-color);
  }

  ::slotted(*) {
    flex: none;
  }

  slot[name$='fix'] {
    cursor: auto;
  }

  ::slotted(:is(input, textarea))::placeholder {
    /* Use ::slotted(:is(input, textarea):placeholder-shown) to style the placeholder */
    /* because ::slotted(...)::placeholder does not work in Safari. */
    font: inherit;
    color: inherit;
  }

  ::slotted(:is(input, textarea):placeholder-shown) {
    color: var(--vaadin-input-field-placeholder-color, var(--vaadin-text-color-secondary));
  }

  :host(:focus-within) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-input-field-border-width, 1px) * -1);
  }

  :host([invalid]) {
    --vaadin-input-field-border-color: var(--vaadin-input-field-error-color, var(--vaadin-text-color));
  }

  :host([readonly]) {
    border-style: dashed;
  }

  :host([readonly]:focus-within) {
    outline-style: dashed;
    --vaadin-input-field-border-color: transparent;
  }

  :host([disabled]) {
    --vaadin-input-field-value-color: var(--vaadin-input-field-disabled-text-color, var(--vaadin-text-color-disabled));
    --vaadin-input-field-background: var(
      --vaadin-input-field-disabled-background,
      var(--vaadin-background-container-strong)
    );
    --vaadin-input-field-border-color: transparent;
  }

  :host([theme~='align-start']) slot:not([name])::slotted(*) {
    text-align: start;
  }

  :host([theme~='align-center']) slot:not([name])::slotted(*) {
    text-align: center;
  }

  :host([theme~='align-end']) slot:not([name])::slotted(*) {
    text-align: end;
  }

  :host([theme~='align-left']) slot:not([name])::slotted(*) {
    text-align: left;
  }

  :host([theme~='align-right']) slot:not([name])::slotted(*) {
    text-align: right;
  }

  @media (forced-colors: active) {
    :host {
      --vaadin-input-field-background: Field;
      --vaadin-input-field-value-color: FieldText;
      --vaadin-input-field-placeholder-color: GrayText;
    }

    :host([disabled]) {
      --vaadin-input-field-value-color: GrayText;
      --vaadin-icon-color: GrayText;
    }
  }
`;var $r=class extends S(q(C(w(b)))){static get is(){return"vaadin-input-container"}static get styles(){return Go}static get properties(){return{disabled:{type:Boolean,reflectToAttribute:!0},readonly:{type:Boolean,reflectToAttribute:!0},invalid:{type:Boolean,reflectToAttribute:!0}}}render(){return g`
      <slot name="prefix"></slot>
      <slot></slot>
      <slot name="suffix"></slot>
    `}ready(){super.ready(),this.addEventListener("pointerdown",e=>{e.target===this&&e.preventDefault()}),this.addEventListener("click",e=>{e.target===this&&this.shadowRoot.querySelector("slot:not([name])").assignedNodes({flatten:!0}).forEach(t=>t.focus&&t.focus())})}};x($r);var Ko=_`
  [part$='button'] {
    color: var(--vaadin-input-field-button-text-color, var(--vaadin-text-color-secondary));
    cursor: var(--vaadin-clickable-cursor);
    touch-action: manipulation;
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
    /* Ensure minimum click target (WCAG) */
    padding: max(0px, (24px - var(--vaadin-icon-size, 1lh)) / 2);
    margin: min(0px, (24px - var(--vaadin-icon-size, 1lh)) / -2);
  }

  /* Icon */
  [part$='button']::before {
    background: currentColor;
    content: '';
    display: block;
    height: var(--vaadin-icon-size, 1lh);
    width: var(--vaadin-icon-size, 1lh);
    mask-size: var(--vaadin-icon-visual-size, 100%);
    mask-position: 50%;
    mask-repeat: no-repeat;
  }

  :host(:is(:not([clear-button-visible][has-value]), [disabled], [readonly])) [part~='clear-button'] {
    display: none;
  }

  [part~='clear-button']::before {
    mask-image: var(--_vaadin-icon-cross);
  }

  :host(:is([readonly], [disabled])) [part$='button'] {
    color: var(--vaadin-text-color-disabled);
    cursor: var(--vaadin-disabled-cursor);
  }

  @media (forced-colors: active) {
    [part$='button']::before {
      background: CanvasText;
    }

    :host([disabled]) [part$='button'] {
      color: GrayText;
    }

    :host([disabled]) [part$='button']::before {
      background: GrayText;
    }
  }
`;var Xo=_`
  :host {
    --_helper-below-field: initial;
    --_helper-above-field: ;
    --_no-helper: initial;
    --_has-helper: ;
    --_no-error: initial;
    --_has-error: ;
    --_gap: var(--vaadin-input-field-container-gap, var(--vaadin-gap-xs));
    --_gap-s: round(var(--_gap) / 3, 2px);
    display: inline-grid;
    grid-template:
      'label' auto var(--_helper-above-field, 'helper' auto) 'baseline' 0 'input' 1fr var(
        --_helper-below-field,
        'helper' auto
      )
      'error' auto / 100%;
    height: fit-content;
    outline: none;
    cursor: default;
    -webkit-tap-highlight-color: transparent;
  }

  :host([has-helper]) {
    --_has-helper: initial;
    --_no-helper: ;
  }

  :host([has-error-message]) {
    --_has-error: initial;
    --_no-error: ;
  }

  :host([hidden]) {
    display: none !important;
  }

  :host(:not([has-label])) [part='label'],
  :host(:not([has-helper])) [part='helper-text'],
  :host(:not([has-error-message])) [part='error-message'] {
    display: none;
  }

  /* Baseline alignment guide */
  :host::before {
    content: '\\2003' / '';
    grid-column: 1;
    grid-row: 1 / baseline;
    align-self: end;
    font-size: var(--vaadin-input-field-value-font-size, inherit);
    line-height: var(--vaadin-input-field-value-line-height, inherit);
    padding: var(
      --vaadin-input-field-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    border: var(--vaadin-input-field-border-width, 1px) solid transparent;
    pointer-events: none;
    margin-bottom: calc(
      var(
          --vaadin-field-baseline-input-height,
          (1lh + var(--vaadin-padding-block-container) * 2 + var(--vaadin-input-field-border-width, 1px) * 2)
        ) *
        -1
    );
  }

  [class$='container'] {
    display: contents;
  }

  [part] {
    grid-column: 1;
  }

  [part='label'] {
    font-size: var(--vaadin-input-field-label-font-size, inherit);
    line-height: var(--vaadin-input-field-label-line-height, inherit);
    font-weight: var(--vaadin-input-field-label-font-weight, 500);
    color: var(--vaadin-input-field-label-color, var(--vaadin-text-color));
    word-break: break-word;
    position: relative;
    grid-area: label;
    margin-bottom: var(--_helper-below-field, var(--_gap)) var(--_helper-above-field, var(--_no-helper, var(--_gap)));
  }

  ::slotted(label) {
    cursor: inherit;
  }

  :host([disabled]) [part='label'],
  :host([disabled]) ::slotted(label) {
    opacity: 0.5;
  }

  :host([disabled]) [part='label'] ::slotted(label) {
    opacity: 1;
  }

  :host([required]) [part='label'] {
    padding-inline-end: 1em;
  }

  [part='required-indicator'] {
    display: inline-block;
    position: absolute;
    width: 1em;
    text-align: center;
    color: var(--vaadin-input-field-required-indicator-color, var(--vaadin-text-color-secondary));
  }

  [part='required-indicator']::after {
    content: var(--vaadin-input-field-required-indicator, '*');
  }

  :host(:not([required])) [part='required-indicator'] {
    display: none;
  }

  [part='label'],
  [part='helper-text'],
  [part='error-message'] {
    width: min-content;
    min-width: 100%;
    box-sizing: border-box;
  }

  [part='input-field'],
  [part='group-field'],
  [part='input-fields'] {
    grid-area: input;
  }

  [part='input-field'] {
    width: var(--vaadin-field-default-width, 12em);
    max-width: 100%;
    min-width: 100%;
  }

  :host([readonly]) [part='input-field'] {
    cursor: default;
  }

  :host([disabled]) [part='input-field'] {
    cursor: var(--vaadin-disabled-cursor);
  }

  [part='helper-text'] {
    font-size: var(--vaadin-input-field-helper-font-size, inherit);
    line-height: var(--vaadin-input-field-helper-line-height, inherit);
    font-weight: var(--vaadin-input-field-helper-font-weight, 400);
    color: var(--vaadin-input-field-helper-color, var(--vaadin-text-color-secondary));
    grid-area: helper;
    margin-top: var(--_helper-above-field, var(--_gap-s)) var(--_helper-below-field, var(--_gap));
    margin-bottom: var(--_helper-above-field, var(--_gap));
  }

  [part='error-message'] {
    font-size: var(--vaadin-input-field-error-font-size, inherit);
    line-height: var(--vaadin-input-field-error-line-height, inherit);
    font-weight: var(--vaadin-input-field-error-font-weight, 400);
    color: var(--vaadin-input-field-error-color, var(--vaadin-text-color));
    display: flex;
    gap: var(--vaadin-gap-xs);
    grid-area: error;
    margin-top: var(--_has-helper, var(--_helper-below-field, var(--_gap-s)) var(--_helper-above-field, var(--_gap)))
      var(--_no-helper, var(--_gap));
  }

  [part='error-message']::before {
    content: '';
    display: inline-block;
    flex: none;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    mask: var(--_vaadin-icon-warn) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    background: currentColor;
  }

  :host([theme~='helper-above-field']) {
    --_helper-above-field: initial;
    --_helper-below-field: ;
  }

  @media (forced-colors: active) {
    [part='error-message']::before {
      background: CanvasText;
    }
  }
`;var Yo=[Xo,Ko];var ri=class extends G{constructor(e,t,i={}){let{uniqueIdPrefix:s}=i;super(e,"input","input",{initializer:(o,n)=>{n.value&&(o.value=n.value),n.type&&o.setAttribute("type",n.type),o.id=this.defaultId,typeof t=="function"&&t(o)},useUniqueId:!0,uniqueIdPrefix:s})}};var Va=r=>class extends r{static get properties(){return{inputElement:{type:Object,readOnly:!0,observer:"_inputElementChanged",sync:!0},type:{type:String,readOnly:!0},value:{type:String,value:"",observer:"_valueChanged",notify:!0,sync:!0}}}constructor(){super(),this._boundOnInput=this._onInput.bind(this),this._boundOnChange=this._onChange.bind(this)}get _hasValue(){return this.value!=null&&this.value!==""}get _inputElementValueProperty(){return"value"}get _inputElementValue(){return this.inputElement?this.inputElement[this._inputElementValueProperty]:void 0}set _inputElementValue(t){this.inputElement&&(this.inputElement[this._inputElementValueProperty]=t)}clear(){this.value="",this._inputElementValue=""}_addInputListeners(t){t.addEventListener("input",this._boundOnInput),t.addEventListener("change",this._boundOnChange)}_removeInputListeners(t){t.removeEventListener("input",this._boundOnInput),t.removeEventListener("change",this._boundOnChange)}_forwardInputValue(t){this.inputElement&&(this._inputElementValue=t??"")}_inputElementChanged(t,i){t?this._addInputListeners(t):i&&this._removeInputListeners(i)}_onInput(t){let i=t.composedPath()[0];this.__userInput=t.isTrusted,this.value=i.value,this.__userInput=!1}_onChange(t){}_toggleHasValue(t){this.toggleAttribute("has-value",t)}_valueChanged(t,i){this._toggleHasValue(this._hasValue),!(t===""&&i===void 0)&&(this.__userInput||this._forwardInputValue(t))}},si=E(Va);var Zo=r=>class extends si(Ot(r)){static get properties(){return{clearButtonVisible:{type:Boolean,reflectToAttribute:!0,value:!1}}}get clearElement(){return console.warn(`Please implement the 'clearElement' property in <${this.localName}>`),null}ready(){super.ready(),this.clearElement&&(this.clearElement.addEventListener("mousedown",t=>this._onClearButtonMouseDown(t)),this.clearElement.addEventListener("click",t=>this._onClearButtonClick(t)))}_onClearButtonClick(t){t.preventDefault(),this._onClearAction()}_onClearButtonMouseDown(t){this._shouldKeepFocusOnClearMousedown()&&t.preventDefault(),Et||this.inputElement.focus()}_onEscape(t){super._onEscape(t),this.clearButtonVisible&&this.value&&!this.readonly&&(t.stopPropagation(),this._onClearAction())}_onClearAction(){this._inputElementValue="",this.inputElement.dispatchEvent(new Event("input",{bubbles:!0,composed:!0})),this.inputElement.dispatchEvent(new Event("change",{bubbles:!0}))}_shouldKeepFocusOnClearMousedown(){return kt(this.inputElement)}};var oi=class{#t;#e=!1;#i;#r;#o;#s;#n;#a=[];#d=[];constructor(e){this.host=e}setTarget(e){this.#t=e,this.#h(),this.#c(),this.#l(),this.#u()}setRequired(e){this.#e=e,this.#u()}setLabel(e){this.#i=e,this.#h()}setLabelledBy(e){this.#r=e,this.#c()}setDescribedBy(e){this.#o=e,this.#l()}setErrorId(e){this.#s=e,this.#l()}setHelperId(e){this.#n=e,this.#l()}#h(){this.#t&&A(this.#t,"aria-label",this.#i)}#c(){this.#t&&(rr(this.#t,"aria-labelledby",this.#a),this.#a=[this.#r],ir(this.#t,"aria-labelledby",this.#a))}#l(){this.#t&&(rr(this.#t,"aria-describedby",this.#d),this.#d=[this.#o,this.#n,this.#s],ir(this.#t,"aria-describedby",this.#d))}#u(){this.#t&&(["input","textarea"].includes(this.#t.localName)||A(this.#t,"aria-required",this.#e))}};var W=document.createElement("div");W.style.position="fixed";W.style.clip="rect(0px, 0px, 0px, 0px)";W.setAttribute("aria-live","polite");document.body.appendChild(W);var ni;function Qo(r,e={}){let t=e.mode||"polite",i=e.timeout??150;t==="alert"?(W.removeAttribute("aria-live"),W.removeAttribute("role"),ni=m.debounce(ni,N,()=>{W.setAttribute("role","alert")})):(ni&&ni.cancel(),W.removeAttribute("role"),W.setAttribute("aria-live",t)),W.textContent="",setTimeout(()=>{W.textContent=r},i)}var ai=class extends V{constructor(e){super(e,"error-message","div")}setErrorMessage(e){this.errorMessage=e,this.updateDefaultNode(this.node)}setInvalid(e){this.invalid=e,this.updateDefaultNode(this.node)}initAddedNode(e){e!==this.defaultNode&&this.initCustomNode(e)}initNode(e){this.updateDefaultNode(e)}initCustomNode(e){e.textContent&&!this.errorMessage&&(this.errorMessage=e.textContent.trim()),super.initCustomNode(e)}restoreDefaultNode(){this.attachDefaultNode()}updateDefaultNode(e){let{errorMessage:t,invalid:i}=this,s=!!(i&&t&&t.trim()!=="");e&&(e.textContent=s?t:"",e.hidden=!s,s&&Qo(t,{mode:"assertive"})),super.updateDefaultNode(e)}};var li=class extends V{constructor(e){super(e,"helper",null)}setHelperText(e){this.helperText=e,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{helperText:e}=this;if(e&&e.trim()!==""){this.tagName="div";let t=this.attachDefaultNode();this.observeNode(t)}}updateDefaultNode(e){e&&(e.textContent=this.helperText),super.updateDefaultNode(e)}initCustomNode(e){super.initCustomNode(e),this.observeNode(e)}};var di=class extends V{constructor(e){super(e,"label","label")}setLabel(e){this.label=e,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{label:e}=this;if(e&&e.trim()!==""){let t=this.attachDefaultNode();this.observeNode(t)}}updateDefaultNode(e){e&&(e.textContent=this.label),super.updateDefaultNode(e)}initCustomNode(e){super.initCustomNode(e),this.observeNode(e)}};var Jo=r=>class extends r{static get properties(){return{label:{type:String,observer:"_labelChanged"}}}constructor(){super(),this._labelController=new di(this),this._labelController.addEventListener("slot-content-changed",t=>{this.toggleAttribute("has-label",t.detail.hasContent)})}get _labelId(){return this._labelNode?.id}get _labelNode(){return this._labelController.node}ready(){super.ready(),this.addController(this._labelController)}_labelChanged(t){this._labelController.setLabel(t)}};var ja=r=>class extends r{static get properties(){return{invalid:{type:Boolean,reflectToAttribute:!0,notify:!0,value:!1,sync:!0},manualValidation:{type:Boolean,value:!1},required:{type:Boolean,reflectToAttribute:!0,sync:!0}}}validate(){let e=this.checkValidity();return this._setInvalid(!e),this.dispatchEvent(new CustomEvent("validated",{detail:{valid:e}})),e}checkValidity(){return!this.required||!!this.value}_setInvalid(e){this._shouldSetInvalid(e)&&(this.invalid=e)}_shouldSetInvalid(e){return!0}_requestValidation(){this.manualValidation||this.validate()}},hi=E(ja);var tn=r=>class extends hi(Jo(r)){static get properties(){return{ariaTarget:{type:Object},errorMessage:{type:String},helperText:{type:String},accessibleName:{type:String},accessibleNameRef:{type:String},accessibleDescriptionRef:{type:String}}}constructor(){super(),this._labelController.addEventListener("slot-content-changed",t=>{this.#t(t)}),this._helperController=new li(this),this._helperController.addEventListener("slot-content-changed",t=>{this.#e(t)}),this._errorController=new ai(this),this._errorController.addEventListener("slot-content-changed",t=>{this.#i(t)}),this._fieldAriaController=new oi(this)}get _errorNode(){return this._errorController.node}get _helperNode(){return this._helperController.node}ready(){super.ready(),this.addController(this._fieldAriaController),this.addController(this._helperController),this.addController(this._errorController)}updated(t){super.updated(t),t.has("invalid")&&this._errorController.setInvalid(this.invalid),t.has("errorMessage")&&this._errorController.setErrorMessage(this.errorMessage),t.has("helperText")&&this._helperController.setHelperText(this.helperText),t.has("ariaTarget")&&this._fieldAriaController.setTarget(this.ariaTarget),t.has("required")&&this._fieldAriaController.setRequired(this.required),t.has("accessibleName")&&this.__updateFieldAriaControllerLabel(),(t.has("accessibleName")||t.has("accessibleNameRef"))&&this.__updateFieldAriaControllerLabelledBy(),t.has("accessibleDescriptionRef")&&this.__updateFieldAriaControllerDescribedBy()}__updateFieldAriaControllerLabel(){this._fieldAriaController.setLabel(this.accessibleName)}__updateFieldAriaControllerLabelledBy(){let t=null;this.accessibleNameRef?t=this.accessibleNameRef:this.hasAttribute("has-label")&&!this.accessibleName&&(t=this._labelNode?.id),this._fieldAriaController.setLabelledBy(t)}__updateFieldAriaControllerDescribedBy(){this._fieldAriaController.setDescribedBy(this.accessibleDescriptionRef)}#t(t){this.__updateFieldAriaControllerLabelledBy()}#e(t){let{hasContent:i}=t.detail;this.toggleAttribute("has-helper",i),i?this._fieldAriaController.setHelperId(this._helperNode?.id):this._fieldAriaController.setHelperId(null)}#i(t){this.toggleAttribute("has-error-message",t.detail.hasContent),setTimeout(()=>{this.invalid?this._fieldAriaController.setErrorId(this._errorNode?.id):this._fieldAriaController.setErrorId(null)})}};var Ua=r=>class extends Ne(hi(si(r))){static get constraints(){return["required"]}static get delegateAttrs(){return[...super.delegateAttrs,"required"]}ready(){super.ready(),this._createConstraintsObserver()}checkValidity(){return this.inputElement&&this._hasValidConstraints(this.constructor.constraints.map(t=>this[t]))?this.inputElement.checkValidity():!this.invalid}_hasValidConstraints(t){return t.some(i=>this.__isValidConstraint(i))}_createConstraintsObserver(){this._createMethodObserver(`_constraintsChanged(stateTarget, ${this.constructor.constraints.join(", ")})`)}_constraintsChanged(t,...i){if(!t)return;let s=this._hasValidConstraints(i),o=this.__previousHasConstraints&&!s;(this._hasValue||this.invalid)&&s?this._requestValidation():o&&!this.manualValidation&&this._setInvalid(!1),this.__previousHasConstraints=s}_onChange(t){t.stopPropagation(),this._requestValidation(),this.dispatchEvent(new CustomEvent("change",{detail:{sourceEvent:t},bubbles:t.bubbles,cancelable:t.cancelable}))}__isValidConstraint(t){return!!t||t===0}},en=E(Ua);var rn=r=>class extends ii(Le(en(tn(Zo(Ot(r)))))){static get properties(){return{allowedCharPattern:{type:String,observer:"_allowedCharPatternChanged"},autoselect:{type:Boolean,value:!1},name:{type:String,reflectToAttribute:!0},placeholder:{type:String,reflectToAttribute:!0},readonly:{type:Boolean,value:!1,reflectToAttribute:!0},title:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"name","type","placeholder","readonly","invalid","title"]}constructor(){super(),this._boundOnPaste=this._onPaste.bind(this),this._boundOnDrop=this._onDrop.bind(this),this._boundOnBeforeInput=this._onBeforeInput.bind(this)}get slotStyles(){let t=this.localName;return[`
          /* Needed for Safari, where ::slotted(...)::placeholder does not work */
          ${t} > :is(input[slot='input'], textarea[slot='textarea'])::placeholder {
            font: inherit;
            color: inherit;
          }

          /* Override built-in autofill styles */
          ${t} > input[slot='input']:autofill {
            -webkit-text-fill-color: var(--vaadin-input-field-autofill-color, black) !important;
            background-clip: text !important;
          }

          ${t}:has(> input[slot='input']:autofill)::part(input-field) {
            --vaadin-input-field-background: var(--vaadin-input-field-autofill-background, lightyellow) !important;
            --vaadin-input-field-value-color: var(--vaadin-input-field-autofill-color, black) !important;
            --vaadin-input-field-button-text-color: var(--vaadin-input-field-autofill-color, black) !important;
          }
        `]}_onFocus(t){super._onFocus(t),this.autoselect&&this.inputElement&&this.inputElement.select()}_addInputListeners(t){super._addInputListeners(t),t.addEventListener("paste",this._boundOnPaste),t.addEventListener("drop",this._boundOnDrop),t.addEventListener("beforeinput",this._boundOnBeforeInput)}_removeInputListeners(t){super._removeInputListeners(t),t.removeEventListener("paste",this._boundOnPaste),t.removeEventListener("drop",this._boundOnDrop),t.removeEventListener("beforeinput",this._boundOnBeforeInput)}_onKeyDown(t){super._onKeyDown(t),this.allowedCharPattern&&!this.__shouldAcceptKey(t)&&t.target===this.inputElement&&(t.preventDefault(),this._markInputPrevented())}_markInputPrevented(){this.setAttribute("input-prevented",""),this._preventInputDebouncer=m.debounce(this._preventInputDebouncer,D.after(200),()=>{this.removeAttribute("input-prevented")})}__shouldAcceptKey(t){return t.metaKey||t.ctrlKey||!t.key||t.key.length!==1||this.__allowedCharRegExp.test(t.key)}_onPaste(t){if(this.allowedCharPattern){let i=t.clipboardData.getData("text");this.__allowedTextRegExp.test(i)||(t.preventDefault(),this._markInputPrevented())}}_onDrop(t){if(this.allowedCharPattern){let i=t.dataTransfer.getData("text");this.__allowedTextRegExp.test(i)||(t.preventDefault(),this._markInputPrevented())}}_onBeforeInput(t){this.allowedCharPattern&&t.data&&!this.__allowedTextRegExp.test(t.data)&&(t.preventDefault(),this._markInputPrevented())}_allowedCharPatternChanged(t){if(t)try{this.__allowedCharRegExp=new RegExp(`^${t}$`,"u"),this.__allowedTextRegExp=new RegExp(`^${t}*$`,"u")}catch(i){console.error(i)}}};var sn=r=>class extends rn(r){static get properties(){return{autocomplete:{type:String},autocorrect:{type:String,reflectToAttribute:!0},autocapitalize:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"autocapitalize","autocomplete","autocorrect"]}_inputElementChanged(t,i){super._inputElementChanged(t,i),t&&(t.value&&t.value!==this.value&&(console.warn(`Please define value on the <${this.localName}> component!`),t.value=""),this.value&&(t.value=this.value))}_setFocused(t){super._setFocused(t),!t&&document.hasFocus()&&this._requestValidation()}_onInput(t){super._onInput(t),this.invalid&&this._requestValidation()}_valueChanged(t,i){super._valueChanged(t,i),i!==void 0&&this.invalid&&this._requestValidation()}};var ci=class{constructor(e,t){this.input=e,t.addEventListener("slot-content-changed",i=>{this.#t(i.detail.node)}),this.#t(t.node)}#t(e){e&&(e.addEventListener("click",this.#e),this.input&&e.setAttribute("for",this.input.id))}#e=()=>{let e=t=>{t.stopImmediatePropagation(),this.input.removeEventListener("click",e)};this.input.addEventListener("click",e)}};var on=r=>class extends sn(r){static get properties(){return{maxlength:{type:Number},minlength:{type:Number},pattern:{type:String},inputMode:{type:String,attribute:"inputmode"}}}static get delegateAttrs(){return[...super.delegateAttrs,"maxlength","minlength","pattern","inputMode"]}static get constraints(){return[...super.constraints,"maxlength","minlength","pattern"]}constructor(){super(),this._setType("text")}get clearElement(){return this.$.clearButton}ready(){super.ready(),this.addController(new ri(this,t=>{this._setInputElement(t),this._setFocusElement(t),this.stateTarget=t,this.ariaTarget=t})),this.addController(new ci(this.inputElement,this._labelController))}};var Rr=class extends on(S(z(C(w(b))))){static get is(){return"vaadin-text-field"}static get styles(){return[Yo]}render(){return g`
      <div class="vaadin-field-container">
        <div part="label">
          <slot name="label"></slot>
          <span part="required-indicator" aria-hidden="true" @click="${this.focus}"></span>
        </div>

        <vaadin-input-container
          part="input-field"
          .readonly="${this.readonly}"
          .disabled="${this.disabled}"
          .invalid="${this.invalid}"
          theme="${M(this._theme)}"
        >
          <slot name="prefix" slot="prefix"></slot>
          <slot name="input"></slot>
          ${this._renderSuffix()}
        </vaadin-input-container>

        <div part="helper-text">
          <slot name="helper"></slot>
        </div>

        <div part="error-message">
          <slot name="error-message"></slot>
        </div>
        <slot name="tooltip"></slot>
      </div>
    `}ready(){super.ready(),this._tooltipController=new F(this),this._tooltipController.setPosition("top"),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}_renderSuffix(){return g`
      <slot name="suffix" slot="suffix"></slot>
      <div id="clearButton" part="field-button clear-button" slot="suffix" aria-hidden="true"></div>
    `}};x(Rr);var nn=document.createElement("template");nn.innerHTML='<svg><defs><g id="vaadin:angle-down"><path d="M13 4v2l-5 5-5-5v-2l5 5z"></path></g><g id="vaadin:angle-up"><path d="M3 12v-2l5-5 5 5v2l-5-5z"></path></g><g id="vaadin:arrow-left"><path d="M7.4 12.5l-3.6-3.5h12.2v-2h-12.2l3.6-3.5-1.5-1.4-5.9 5.9 5.9 5.9z"></path></g><g id="vaadin:arrow-right"><path d="M8.6 3.5l3.5 3.5h-12.1v2h12.1l-3.5 3.5 1.4 1.4 6-5.9-6-5.9z"></path></g><g id="vaadin:check"><path d="M7.3 14.2l-7.1-5.2 1.7-2.4 4.8 3.5 6.6-8.5 2.3 1.8z"></path></g><g id="vaadin:close-small"><path d="M12.96 4.46l-1.42-1.42-3.54 3.55-3.54-3.55-1.42 1.42 3.55 3.54-3.55 3.54 1.42 1.42 3.54-3.55 3.54 3.55 1.42-1.42-3.55-3.54 3.55-3.54z"></path></g><g id="vaadin:copy-o"><path d="M13 3h-3l-3-3h-7v13h6v3h10v-10l-3-3zM7 1l2 2h-2v-2zM1 12v-11h5v3h3v8h-8zM15 15h-8v-2h3v-9h2v3h3v8zM13 6v-2l2 2h-2z"></path></g><g id="vaadin:film"><path d="M0 0v16h1v-1h1v1h12v-1h1v1h1v-16h-16zM2 14h-1v-1h1v1zM2 12h-1v-1h1v1zM2 10h-1v-1h1v1zM2 8h-1v-1h1v1zM2 6h-1v-1h1v1zM2 4h-1v-1h1v1zM2 2h-1v-1h1v1zM13 15h-10v-6h10v6zM13 7h-10v-6h10v6zM15 14h-1v-1h1v1zM15 12h-1v-1h1v1zM15 10h-1v-1h1v1zM15 8h-1v-1h1v1zM15 6h-1v-1h1v1zM15 4h-1v-1h1v1zM15 2h-1v-1h1v1z"></path></g><g id="vaadin:folder-open-o"><path d="M14 6v-2h-7l-1-2h-4l-1 2h-1v11h14l2-9h-2zM14.9 7l-1.6 7-11.9-0.1 2.3-6.9h11.2zM1 5h0.6l1-2h2.6l1.2 2h6.6v1h-10l-2 5.9v-6.9z"></path></g><g id="vaadin:lightbulb"><path d="M8 0c-2.761 0-5 2.239-5 5 0.013 1.672 0.878 3.138 2.182 3.989l0.818 2.011c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5h0.41c0.342 0.55 0.915 0.929 1.581 0.999 0.684-0.071 1.258-0.449 1.594-0.99l0.415-0.009c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5l0.8-2c1.322-0.862 2.187-2.328 2.2-3.998 0-2.763-2.239-5.002-5-5.002zM10.25 8.21l-0.25 0.17-0.11 0.29-0.89 2.14c-0.042 0.111-0.147 0.189-0.27 0.19h-1.51c-0.103-0.020-0.186-0.093-0.219-0.188l-0.871-2.142-0.13-0.29-0.25-0.18c-1.045-0.7-1.729-1.868-1.75-3.197-0-2.212 1.791-4.003 4-4.003s4 1.791 4 4c-0.017 1.336-0.702 2.509-1.736 3.201z"></path><path d="M10.29 3c-0.574-0.612-1.387-0.995-2.289-1l-0.001 1c0.585 0.002 1.115 0.238 1.5 0.62 0.278 0.386 0.459 0.858 0.499 1.37l1.001 0.009c-0.045-0.756-0.305-1.443-0.718-2.011z"></path></g><g id="vaadin:list"><path d="M0 0h4v3h-4v-3z"></path><path d="M0 4h4v3h-4v-3z"></path><path d="M0 12h4v3h-4v-3z"></path><path d="M0 8h4v3h-4v-3z"></path><path d="M5 0h11v3h-11v-3z"></path><path d="M5 4h11v3h-11v-3z"></path><path d="M5 12h11v3h-11v-3z"></path><path d="M5 8h11v3h-11v-3z"></path></g><g id="vaadin:picture"><path d="M16 14h-16v-12h16v12zM1 13h14v-10h-14v10z"></path><path d="M2 10v2h12v-1c0 0 0.2-1.7-2-2-1.9-0.3-2.2 0.6-3.8 0.6-1.1 0-0.9-1.6-3.2-1.6-1.7 0-3 2-3 2z"></path><path d="M13 6c0 1.105-0.895 2-2 2s-2-0.895-2-2c0-1.105 0.895-2 2-2s2 0.895 2 2z"></path></g><g id="vaadin:play"><path d="M2 1v14l12-7z"></path></g><g id="vaadin:search"><path d="M15.7 14.3l-4.2-4.2c-0.2-0.2-0.5-0.3-0.8-0.3 0.8-1 1.3-2.4 1.3-3.8 0-3.3-2.7-6-6-6s-6 2.7-6 6 2.7 6 6 6c1.4 0 2.8-0.5 3.8-1.4 0 0.3 0 0.6 0.3 0.8l4.2 4.2c0.2 0.2 0.5 0.3 0.7 0.3s0.5-0.1 0.7-0.3c0.4-0.3 0.4-0.9 0-1.3zM6 10.5c-2.5 0-4.5-2-4.5-4.5s2-4.5 4.5-4.5 4.5 2 4.5 4.5-2 4.5-4.5 4.5z"></path></g><g id="vaadin:warning"><path d="M8 1l-8 14h16l-8-14zM8 13c-0.6 0-1-0.4-1-1s0.4-1 1-1 1 0.4 1 1c0 0.6-0.4 1-1 1zM7 10v-4h2v4h-2z"></path></g></defs></svg>';he.register("vaadin",16,nn);})();
/*! Bundled license information:

@vaadin/component-base/src/browser-utils.js:
@vaadin/component-base/src/define.js:
@vaadin/component-base/src/dir-mixin.js:
@vaadin/component-base/src/element-mixin.js:
@vaadin/component-base/src/polylit-mixin.js:
@vaadin/vaadin-themable-mixin/src/css-property-observer.js:
@vaadin/vaadin-themable-mixin/src/css-utils.js:
@vaadin/vaadin-themable-mixin/src/lumo-injector.js:
@vaadin/vaadin-themable-mixin/lumo-injection-mixin.js:
@vaadin/a11y-base/src/aria-modal-controller.js:
@vaadin/a11y-base/src/focus-utils.js:
@vaadin/a11y-base/src/focus-trap-controller.js:
@vaadin/component-base/src/dom-utils.js:
@vaadin/a11y-base/src/disabled-mixin.js:
@vaadin/a11y-base/src/keyboard-mixin.js:
@vaadin/a11y-base/src/active-mixin.js:
@vaadin/a11y-base/src/focus-mixin.js:
@vaadin/a11y-base/src/tabindex-mixin.js:
@vaadin/a11y-base/src/styles/sr-only-styles.js:
@vaadin/component-base/src/unique-id-utils.js:
@vaadin/component-base/src/slot-controller.js:
@vaadin/a11y-base/src/delegate-focus-mixin.js:
@vaadin/component-base/src/delegate-state-mixin.js:
@vaadin/component-base/src/virtualizer-iron-list-adapter.js:
@vaadin/component-base/src/data-provider-controller/cache.js:
@vaadin/component-base/src/data-provider-controller/helpers.js:
@vaadin/component-base/src/data-provider-controller/data-provider-controller.js:
@vaadin/component-base/src/dir-utils.js:
@vaadin/component-base/src/overflow-controller.js:
@vaadin/icon/src/vaadin-icon-svg.js:
@vaadin/icon/src/vaadin-iconset-mixin.js:
@vaadin/icon/src/vaadin-iconset.js:
@vaadin/component-base/src/resize-mixin.js:
@vaadin/icon/src/vaadin-icon-helpers.js:
@vaadin/icon/src/vaadin-icon-font-size-mixin.js:
@vaadin/icon/src/vaadin-icon-mixin.js:
@vaadin/icon/src/vaadin-icon.js:
@vaadin/component-base/src/slot-styles-mixin.js:
@vaadin/input-container/src/styles/vaadin-input-container-base-styles.js:
@vaadin/input-container/src/vaadin-input-container.js:
@vaadin/field-base/src/styles/button-base-styles.js:
@vaadin/field-base/src/styles/field-base-styles.js:
@vaadin/field-base/src/styles/input-field-shared-styles.js:
@vaadin/field-base/src/input-controller.js:
@vaadin/field-base/src/input-mixin.js:
@vaadin/field-base/src/clear-button-mixin.js:
@vaadin/a11y-base/src/field-aria-controller.js:
@vaadin/field-base/src/error-controller.js:
@vaadin/field-base/src/helper-controller.js:
@vaadin/field-base/src/label-controller.js:
@vaadin/field-base/src/label-mixin.js:
@vaadin/field-base/src/validate-mixin.js:
@vaadin/field-base/src/field-mixin.js:
@vaadin/field-base/src/input-constraints-mixin.js:
@vaadin/field-base/src/input-control-mixin.js:
@vaadin/field-base/src/input-field-mixin.js:
@vaadin/field-base/src/labelled-input-controller.js:
@vaadin/text-field/src/vaadin-text-field-mixin.js:
  (**
   * @license
   * Copyright (c) 2021 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/app-layout/src/detect-ios-navbar.js:
@vaadin/app-layout/src/styles/vaadin-app-layout-base-styles.js:
@vaadin/app-layout/src/vaadin-app-layout-mixin.js:
@vaadin/app-layout/src/vaadin-app-layout.js:
@vaadin/app-layout/src/styles/vaadin-drawer-toggle-base-styles.js:
@vaadin/app-layout/src/vaadin-drawer-toggle.js:
  (**
   * @license
   * Copyright (c) 2018 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@lit/reactive-element/css-tag.js:
  (**
   * @license
   * Copyright 2019 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)

@lit/reactive-element/reactive-element.js:
lit-html/lit-html.js:
lit-element/lit-element.js:
lit-html/directive.js:
lit-html/directives/cache.js:
lit-html/directives/repeat.js:
lit-html/async-directive.js:
lit-html/directives/unsafe-html.js:
lit-html/directives/unsafe-svg.js:
  (**
   * @license
   * Copyright 2017 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)

lit-html/is-server.js:
  (**
   * @license
   * Copyright 2022 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)

@vaadin/component-base/src/async.js:
  (**
   * @license
   * Copyright (c) 2017 The Polymer Project Authors. All rights reserved.
   * This code may only be used under the BSD style license found at http://polymer.github.io/LICENSE.txt
   * The complete set of authors may be found at http://polymer.github.io/AUTHORS.txt
   * The complete set of contributors may be found at http://polymer.github.io/CONTRIBUTORS.txt
   * Code distributed by Google as part of the polymer project is also
   * subject to an additional IP rights grant found at http://polymer.github.io/PATENTS.txt
   *)

@vaadin/component-base/src/debounce.js:
@vaadin/component-base/src/gestures.js:
  (**
  @license
  Copyright (c) 2017 The Polymer Project Authors. All rights reserved.
  This code may only be used under the BSD style license found at http://polymer.github.io/LICENSE.txt
  The complete set of authors may be found at http://polymer.github.io/AUTHORS.txt
  The complete set of contributors may be found at http://polymer.github.io/CONTRIBUTORS.txt
  Code distributed by Google as part of the polymer project is also
  subject to an additional IP rights grant found at http://polymer.github.io/PATENTS.txt
  *)

@vaadin/component-base/src/path-utils.js:
@vaadin/component-base/src/slot-observer.js:
@vaadin/component-base/src/url-utils.js:
@vaadin/side-nav/src/location.js:
@vaadin/side-nav/src/styles/vaadin-side-nav-shared-base-styles.js:
@vaadin/side-nav/src/styles/vaadin-side-nav-item-base-styles.js:
@vaadin/side-nav/src/vaadin-side-nav-children-mixin.js:
@vaadin/side-nav/src/vaadin-side-nav-item.js:
@vaadin/side-nav/src/styles/vaadin-side-nav-base-styles.js:
@vaadin/side-nav/src/vaadin-side-nav.js:
  (**
   * @license
   * Copyright (c) 2023 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/component-base/src/css-utils.js:
@vaadin/component-base/src/i18n-mixin.js:
@vaadin/details/src/styles/vaadin-details-summary-base-styles.js:
  (**
   * @license
   * Copyright (c) 2025 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/component-base/src/warnings.js:
@vaadin/vaadin-themable-mixin/src/lumo-modules.js:
@vaadin/component-base/src/virtualizer.js:
@vaadin/grid/src/array-data-provider.js:
  (**
   * @license
   * Copyright (c) 2000 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/vaadin-themable-mixin/vaadin-theme-property-mixin.js:
@vaadin/vaadin-themable-mixin/vaadin-themable-mixin.js:
@vaadin/component-base/src/styles/style-props.js:
@vaadin/button/src/styles/vaadin-button-base-styles.js:
@vaadin/button/src/vaadin-button-mixin.js:
@vaadin/button/src/vaadin-button.js:
@vaadin/icon/src/styles/vaadin-icon-base-styles.js:
@vaadin/text-field/src/vaadin-text-field.js:
  (**
   * @license
   * Copyright (c) 2017 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/a11y-base/src/aria-hidden.js:
  (**
   * @license
   * Copyright (c) 2017 Anton Korzunov
   * SPDX-License-Identifier: MIT
   *)

@vaadin/component-base/src/object-utils.js:
@vaadin/badge/src/styles/vaadin-badge-base-styles.js:
@vaadin/badge/src/vaadin-badge.js:
@vaadin/component-base/src/directives/part-map.js:
  (**
   * @license
   * Copyright (c) 2026 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

lit-html/directives/class-map.js:
lit-html/directives/if-defined.js:
lit-html/directives/style-map.js:
  (**
   * @license
   * Copyright 2018 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)

@vaadin/component-base/src/tooltip-controller.js:
@vaadin/component-base/src/slot-child-observe-controller.js:
@vaadin/a11y-base/src/announce.js:
  (**
   * @license
   * Copyright (c) 2022 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/details/src/vaadin-details-summary.js:
@vaadin/details/src/content-controller.js:
@vaadin/details/src/collapsible-mixin.js:
@vaadin/details/src/summary-controller.js:
@vaadin/details/src/vaadin-details-base-mixin.js:
@vaadin/details/src/vaadin-details.js:
  (**
   * @license
   * Copyright (c) 2019 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/grid/src/vaadin-grid-helpers.js:
@vaadin/grid/src/vaadin-grid-column-mixin.js:
@vaadin/grid/src/vaadin-grid-column.js:
@vaadin/grid/src/styles/vaadin-grid-base-styles.js:
@vaadin/grid/src/vaadin-grid-a11y-mixin.js:
@vaadin/grid/src/vaadin-grid-active-item-mixin.js:
@vaadin/grid/src/vaadin-grid-array-data-provider-mixin.js:
@vaadin/grid/src/vaadin-grid-column-auto-width-mixin.js:
@vaadin/grid/src/vaadin-grid-column-reordering-mixin.js:
@vaadin/grid/src/vaadin-grid-column-resizing-mixin.js:
@vaadin/grid/src/vaadin-grid-data-provider-mixin.js:
@vaadin/grid/src/vaadin-grid-drag-and-drop-mixin.js:
@vaadin/grid/src/vaadin-grid-dynamic-columns-mixin.js:
@vaadin/grid/src/vaadin-grid-event-context-mixin.js:
@vaadin/grid/src/vaadin-grid-filter-mixin.js:
@vaadin/grid/src/directives/cell-content-directive.js:
@vaadin/grid/src/vaadin-grid-header-footer-rendering-mixin.js:
@vaadin/grid/src/vaadin-grid-keyboard-navigation-mixin.js:
@vaadin/grid/src/vaadin-grid-resize-mixin.js:
@vaadin/grid/src/vaadin-grid-row-details-mixin.js:
@vaadin/grid/src/vaadin-grid-scroll-mixin.js:
@vaadin/grid/src/vaadin-grid-selection-mixin.js:
@vaadin/grid/src/vaadin-grid-sort-mixin.js:
@vaadin/grid/src/vaadin-grid-styling-mixin.js:
@vaadin/grid/src/vaadin-grid-mixin.js:
@vaadin/grid/src/vaadin-grid.js:
  (**
   * @license
   * Copyright (c) 2016 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/component-base/src/iron-list-core.js:
  (**
   * @license
   * Copyright (c) 2016 The Polymer Project Authors. All rights reserved.
   * This code may only be used under the BSD style license found at http://polymer.github.io/LICENSE.txt
   * The complete set of authors may be found at http://polymer.github.io/AUTHORS.txt
   * The complete set of contributors may be found at http://polymer.github.io/CONTRIBUTORS.txt
   * Code distributed by Google as part of the polymer project is also
   * subject to an additional IP rights grant found at http://polymer.github.io/PATENTS.txt
   *)

lit-html/directive-helpers.js:
  (**
   * @license
   * Copyright 2020 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)
*/
