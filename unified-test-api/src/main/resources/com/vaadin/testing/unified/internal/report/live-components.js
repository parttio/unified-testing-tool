/* Vaadin web components 25.4.1 and Lit for the Unified Report's live mode: unified-test-api/report-bundle */
(()=>{var jt=o=>o.test(navigator.userAgent),qi=o=>o.test(navigator.platform),hl=o=>o.test(navigator.vendor),bt=jt(/Android/u),Gi=jt(/Chrome/u)&&hl(/Google Inc/u),uh=jt(/Firefox/u),cl=qi(/^iPad/u)||qi(/^Mac/u)&&navigator.maxTouchPoints>1,ul=qi(/^iPhone/u),ie=ul||cl,be=jt(/^((?!chrome|android).)*safari/iu),de=(()=>{try{return document.createEvent("TouchEvent"),!0}catch{return!1}})();function Bo(){if(ie){let o=window.innerHeight,e=window.innerWidth>o,t=document.documentElement.clientHeight;e&&t>o?document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom",`${t-o}px`):document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom","")}}Bo();window.addEventListener("resize",Bo);var Ut=globalThis,Wt=Ut.ShadowRoot&&(Ut.ShadyCSS===void 0||Ut.ShadyCSS.nativeShadow)&&"adoptedStyleSheets"in Document.prototype&&"replace"in CSSStyleSheet.prototype,Ki=Symbol(),No=new WeakMap,We=class{constructor(i,e,t){if(this._$cssResult$=!0,t!==Ki)throw Error("CSSResult is not constructable. Use `unsafeCSS` or `css` instead.");this.cssText=i,this.t=e}get styleSheet(){let i=this.o,e=this.t;if(Wt&&i===void 0){let t=e!==void 0&&e.length===1;t&&(i=No.get(e)),i===void 0&&((this.o=i=new CSSStyleSheet).replaceSync(this.cssText),t&&No.set(e,i))}return i}toString(){return this.cssText}},v=o=>new We(typeof o=="string"?o:o+"",void 0,Ki),u=(o,...i)=>{let e=o.length===1?o[0]:i.reduce((t,r,s)=>t+(n=>{if(n._$cssResult$===!0)return n.cssText;if(typeof n=="number")return n;throw Error("Value passed to 'css' function must be a 'css' function result: "+n+". Use 'unsafeCSS' to pass non-literal values, but take care to ensure page security.")})(r)+o[s+1],o[0]);return new We(e,o,Ki)},qt=(o,i)=>{if(Wt)o.adoptedStyleSheets=i.map(e=>e instanceof CSSStyleSheet?e:e.styleSheet);else for(let e of i){let t=document.createElement("style"),r=Ut.litNonce;r!==void 0&&t.setAttribute("nonce",r),t.textContent=e.cssText,o.appendChild(t)}},Yi=Wt?o=>o:o=>o instanceof CSSStyleSheet?(i=>{let e="";for(let t of i.cssRules)e+=t.cssText;return v(e)})(o):o;var{is:pl,defineProperty:fl,getOwnPropertyDescriptor:ml,getOwnPropertyNames:_l,getOwnPropertySymbols:gl,getPrototypeOf:vl}=Object,Gt=globalThis,Ho=Gt.trustedTypes,bl=Ho?Ho.emptyScript:"",yl=Gt.reactiveElementPolyfillSupport,yt=(o,i)=>o,Xi={toAttribute(o,i){switch(i){case Boolean:o=o?bl:null;break;case Object:case Array:o=o==null?o:JSON.stringify(o)}return o},fromAttribute(o,i){let e=o;switch(i){case Boolean:e=o!==null;break;case Number:e=o===null?null:Number(o);break;case Object:case Array:try{e=JSON.parse(o)}catch{e=null}}return e}},Kt=(o,i)=>!pl(o,i),Vo={attribute:!0,type:String,converter:Xi,reflect:!1,useDefault:!1,hasChanged:Kt};Symbol.metadata??=Symbol("metadata"),Gt.litPropertyMetadata??=new WeakMap;var he=class extends HTMLElement{static addInitializer(i){this._$Ei(),(this.l??=[]).push(i)}static get observedAttributes(){return this.finalize(),this._$Eh&&[...this._$Eh.keys()]}static createProperty(i,e=Vo){if(e.state&&(e.attribute=!1),this._$Ei(),this.prototype.hasOwnProperty(i)&&((e=Object.create(e)).wrapped=!0),this.elementProperties.set(i,e),!e.noAccessor){let t=Symbol(),r=this.getPropertyDescriptor(i,t,e);r!==void 0&&fl(this.prototype,i,r)}}static getPropertyDescriptor(i,e,t){let{get:r,set:s}=ml(this.prototype,i)??{get(){return this[e]},set(n){this[e]=n}};return{get:r,set(n){let a=r?.call(this);s?.call(this,n),this.requestUpdate(i,a,t)},configurable:!0,enumerable:!0}}static getPropertyOptions(i){return this.elementProperties.get(i)??Vo}static _$Ei(){if(this.hasOwnProperty(yt("elementProperties")))return;let i=vl(this);i.finalize(),i.l!==void 0&&(this.l=[...i.l]),this.elementProperties=new Map(i.elementProperties)}static finalize(){if(this.hasOwnProperty(yt("finalized")))return;if(this.finalized=!0,this._$Ei(),this.hasOwnProperty(yt("properties"))){let e=this.properties,t=[..._l(e),...gl(e)];for(let r of t)this.createProperty(r,e[r])}let i=this[Symbol.metadata];if(i!==null){let e=litPropertyMetadata.get(i);if(e!==void 0)for(let[t,r]of e)this.elementProperties.set(t,r)}this._$Eh=new Map;for(let[e,t]of this.elementProperties){let r=this._$Eu(e,t);r!==void 0&&this._$Eh.set(r,e)}this.elementStyles=this.finalizeStyles(this.styles)}static finalizeStyles(i){let e=[];if(Array.isArray(i)){let t=new Set(i.flat(1/0).reverse());for(let r of t)e.unshift(Yi(r))}else i!==void 0&&e.push(Yi(i));return e}static _$Eu(i,e){let t=e.attribute;return t===!1?void 0:typeof t=="string"?t:typeof i=="string"?i.toLowerCase():void 0}constructor(){super(),this._$Ep=void 0,this.isUpdatePending=!1,this.hasUpdated=!1,this._$Em=null,this._$Ev()}_$Ev(){this._$ES=new Promise(i=>this.enableUpdating=i),this._$AL=new Map,this._$E_(),this.requestUpdate(),this.constructor.l?.forEach(i=>i(this))}addController(i){(this._$EO??=new Set).add(i),this.renderRoot!==void 0&&this.isConnected&&i.hostConnected?.()}removeController(i){this._$EO?.delete(i)}_$E_(){let i=new Map,e=this.constructor.elementProperties;for(let t of e.keys())this.hasOwnProperty(t)&&(i.set(t,this[t]),delete this[t]);i.size>0&&(this._$Ep=i)}createRenderRoot(){let i=this.shadowRoot??this.attachShadow(this.constructor.shadowRootOptions);return qt(i,this.constructor.elementStyles),i}connectedCallback(){this.renderRoot??=this.createRenderRoot(),this.enableUpdating(!0),this._$EO?.forEach(i=>i.hostConnected?.())}enableUpdating(i){}disconnectedCallback(){this._$EO?.forEach(i=>i.hostDisconnected?.())}attributeChangedCallback(i,e,t){this._$AK(i,t)}_$ET(i,e){let t=this.constructor.elementProperties.get(i),r=this.constructor._$Eu(i,t);if(r!==void 0&&t.reflect===!0){let s=(t.converter?.toAttribute!==void 0?t.converter:Xi).toAttribute(e,t.type);this._$Em=i,s==null?this.removeAttribute(r):this.setAttribute(r,s),this._$Em=null}}_$AK(i,e){let t=this.constructor,r=t._$Eh.get(i);if(r!==void 0&&this._$Em!==r){let s=t.getPropertyOptions(r),n=typeof s.converter=="function"?{fromAttribute:s.converter}:s.converter?.fromAttribute!==void 0?s.converter:Xi;this._$Em=r;let a=n.fromAttribute(e,s.type);this[r]=a??this._$Ej?.get(r)??a,this._$Em=null}}requestUpdate(i,e,t,r=!1,s){if(i!==void 0){let n=this.constructor;if(r===!1&&(s=this[i]),t??=n.getPropertyOptions(i),!((t.hasChanged??Kt)(s,e)||t.useDefault&&t.reflect&&s===this._$Ej?.get(i)&&!this.hasAttribute(n._$Eu(i,t))))return;this.C(i,e,t)}this.isUpdatePending===!1&&(this._$ES=this._$EP())}C(i,e,{useDefault:t,reflect:r,wrapped:s},n){t&&!(this._$Ej??=new Map).has(i)&&(this._$Ej.set(i,n??e??this[i]),s!==!0||n!==void 0)||(this._$AL.has(i)||(this.hasUpdated||t||(e=void 0),this._$AL.set(i,e)),r===!0&&this._$Em!==i&&(this._$Eq??=new Set).add(i))}async _$EP(){this.isUpdatePending=!0;try{await this._$ES}catch(e){Promise.reject(e)}let i=this.scheduleUpdate();return i!=null&&await i,!this.isUpdatePending}scheduleUpdate(){return this.performUpdate()}performUpdate(){if(!this.isUpdatePending)return;if(!this.hasUpdated){if(this.renderRoot??=this.createRenderRoot(),this._$Ep){for(let[r,s]of this._$Ep)this[r]=s;this._$Ep=void 0}let t=this.constructor.elementProperties;if(t.size>0)for(let[r,s]of t){let{wrapped:n}=s,a=this[r];n!==!0||this._$AL.has(r)||a===void 0||this.C(r,void 0,s,a)}}let i=!1,e=this._$AL;try{i=this.shouldUpdate(e),i?(this.willUpdate(e),this._$EO?.forEach(t=>t.hostUpdate?.()),this.update(e)):this._$EM()}catch(t){throw i=!1,this._$EM(),t}i&&this._$AE(e)}willUpdate(i){}_$AE(i){this._$EO?.forEach(e=>e.hostUpdated?.()),this.hasUpdated||(this.hasUpdated=!0,this.firstUpdated(i)),this.updated(i)}_$EM(){this._$AL=new Map,this.isUpdatePending=!1}get updateComplete(){return this.getUpdateComplete()}getUpdateComplete(){return this._$ES}shouldUpdate(i){return!0}update(i){this._$Eq&&=this._$Eq.forEach(e=>this._$ET(e,this[e])),this._$EM()}updated(i){}firstUpdated(i){}};he.elementStyles=[],he.shadowRootOptions={mode:"open"},he[yt("elementProperties")]=new Map,he[yt("finalized")]=new Map,yl?.({ReactiveElement:he}),(Gt.reactiveElementVersions??=[]).push("2.1.2");var Qi=globalThis,jo=o=>o,Yt=Qi.trustedTypes,Uo=Yt?Yt.createPolicy("lit-html",{createHTML:o=>o}):void 0,Ji="$lit$",ce=`lit$${Math.random().toFixed(9).slice(2)}$`,er="?"+ce,xl=`<${er}>`,Oe=document,wt=()=>Oe.createComment(""),Ct=o=>o===null||typeof o!="object"&&typeof o!="function",tr=Array.isArray,Xo=o=>tr(o)||typeof o?.[Symbol.iterator]=="function",Zi=`[ 	
\f\r]`,xt=/<(?:(!--|\/[^a-zA-Z])|(\/?[a-zA-Z][^>\s]*)|(\/?$))/g,Wo=/-->/g,qo=/>/g,$e=RegExp(`>|${Zi}(?:([^\\s"'>=/]+)(${Zi}*=${Zi}*(?:[^ 	
\f\r"'\`<>=]|("|')|))|$)`,"g"),Go=/'/g,Ko=/"/g,Zo=/^(?:script|style|textarea|title)$/i,ir=o=>(i,...e)=>({_$litType$:o,strings:i,values:e}),p=ir(1),ti=ir(2),yh=ir(3),z=Symbol.for("lit-noChange"),x=Symbol.for("lit-nothing"),Yo=new WeakMap,ze=Oe.createTreeWalker(Oe,129);function Qo(o,i){if(!tr(o)||!o.hasOwnProperty("raw"))throw Error("invalid template strings array");return Uo!==void 0?Uo.createHTML(i):i}var Jo=(o,i)=>{let e=o.length-1,t=[],r,s=i===2?"<svg>":i===3?"<math>":"",n=xt;for(let a=0;a<e;a++){let l=o[a],d,c,h=-1,f=0;for(;f<l.length&&(n.lastIndex=f,c=n.exec(l),c!==null);)f=n.lastIndex,n===xt?c[1]==="!--"?n=Wo:c[1]!==void 0?n=qo:c[2]!==void 0?(Zo.test(c[2])&&(r=RegExp("</"+c[2],"g")),n=$e):c[3]!==void 0&&(n=$e):n===$e?c[0]===">"?(n=r??xt,h=-1):c[1]===void 0?h=-2:(h=n.lastIndex-c[2].length,d=c[1],n=c[3]===void 0?$e:c[3]==='"'?Ko:Go):n===Ko||n===Go?n=$e:n===Wo||n===qo?n=xt:(n=$e,r=void 0);let b=n===$e&&o[a+1].startsWith("/>")?" ":"";s+=n===xt?l+xl:h>=0?(t.push(d),l.slice(0,h)+Ji+l.slice(h)+ce+b):l+ce+(h===-2?a:b)}return[Qo(o,s+(o[e]||"<?>")+(i===2?"</svg>":i===3?"</math>":"")),t]},St=class o{constructor({strings:i,_$litType$:e},t){let r;this.parts=[];let s=0,n=0,a=i.length-1,l=this.parts,[d,c]=Jo(i,e);if(this.el=o.createElement(d,t),ze.currentNode=this.el.content,e===2||e===3){let h=this.el.content.firstChild;h.replaceWith(...h.childNodes)}for(;(r=ze.nextNode())!==null&&l.length<a;){if(r.nodeType===1){if(r.hasAttributes())for(let h of r.getAttributeNames())if(h.endsWith(Ji)){let f=c[n++],b=r.getAttribute(h).split(ce),C=/([.?@])?(.*)/.exec(f);l.push({type:1,index:s,name:C[2],strings:b,ctor:C[1]==="."?Zt:C[1]==="?"?Qt:C[1]==="@"?Jt:Le}),r.removeAttribute(h)}else h.startsWith(ce)&&(l.push({type:6,index:s}),r.removeAttribute(h));if(Zo.test(r.tagName)){let h=r.textContent.split(ce),f=h.length-1;if(f>0){r.textContent=Yt?Yt.emptyScript:"";for(let b=0;b<f;b++)r.append(h[b],wt()),ze.nextNode(),l.push({type:2,index:++s});r.append(h[f],wt())}}}else if(r.nodeType===8)if(r.data===er)l.push({type:2,index:s});else{let h=-1;for(;(h=r.data.indexOf(ce,h+1))!==-1;)l.push({type:7,index:s}),h+=ce.length-1}s++}}static createElement(i,e){let t=Oe.createElement("template");return t.innerHTML=i,t}};function Re(o,i,e=o,t){if(i===z)return i;let r=t!==void 0?e._$Co?.[t]:e._$Cl,s=Ct(i)?void 0:i._$litDirective$;return r?.constructor!==s&&(r?._$AO?.(!1),s===void 0?r=void 0:(r=new s(o),r._$AT(o,e,t)),t!==void 0?(e._$Co??=[])[t]=r:e._$Cl=r),r!==void 0&&(i=Re(o,r._$AS(o,i.values),r,t)),i}var Xt=class{constructor(i,e){this._$AV=[],this._$AN=void 0,this._$AD=i,this._$AM=e}get parentNode(){return this._$AM.parentNode}get _$AU(){return this._$AM._$AU}u(i){let{el:{content:e},parts:t}=this._$AD,r=(i?.creationScope??Oe).importNode(e,!0);ze.currentNode=r;let s=ze.nextNode(),n=0,a=0,l=t[0];for(;l!==void 0;){if(n===l.index){let d;l.type===2?d=new qe(s,s.nextSibling,this,i):l.type===1?d=new l.ctor(s,l.name,l.strings,this,i):l.type===6&&(d=new ei(s,this,i)),this._$AV.push(d),l=t[++a]}n!==l?.index&&(s=ze.nextNode(),n++)}return ze.currentNode=Oe,r}p(i){let e=0;for(let t of this._$AV)t!==void 0&&(t.strings!==void 0?(t._$AI(i,t,e),e+=t.strings.length-2):t._$AI(i[e])),e++}},qe=class o{get _$AU(){return this._$AM?._$AU??this._$Cv}constructor(i,e,t,r){this.type=2,this._$AH=x,this._$AN=void 0,this._$AA=i,this._$AB=e,this._$AM=t,this.options=r,this._$Cv=r?.isConnected??!0}get parentNode(){let i=this._$AA.parentNode,e=this._$AM;return e!==void 0&&i?.nodeType===11&&(i=e.parentNode),i}get startNode(){return this._$AA}get endNode(){return this._$AB}_$AI(i,e=this){i=Re(this,i,e),Ct(i)?i===x||i==null||i===""?(this._$AH!==x&&this._$AR(),this._$AH=x):i!==this._$AH&&i!==z&&this._(i):i._$litType$!==void 0?this.$(i):i.nodeType!==void 0?this.T(i):Xo(i)?this.k(i):this._(i)}O(i){return this._$AA.parentNode.insertBefore(i,this._$AB)}T(i){this._$AH!==i&&(this._$AR(),this._$AH=this.O(i))}_(i){this._$AH!==x&&Ct(this._$AH)?this._$AA.nextSibling.data=i:this.T(Oe.createTextNode(i)),this._$AH=i}$(i){let{values:e,_$litType$:t}=i,r=typeof t=="number"?this._$AC(i):(t.el===void 0&&(t.el=St.createElement(Qo(t.h,t.h[0]),this.options)),t);if(this._$AH?._$AD===r)this._$AH.p(e);else{let s=new Xt(r,this),n=s.u(this.options);s.p(e),this.T(n),this._$AH=s}}_$AC(i){let e=Yo.get(i.strings);return e===void 0&&Yo.set(i.strings,e=new St(i)),e}k(i){tr(this._$AH)||(this._$AH=[],this._$AR());let e=this._$AH,t,r=0;for(let s of i)r===e.length?e.push(t=new o(this.O(wt()),this.O(wt()),this,this.options)):t=e[r],t._$AI(s),r++;r<e.length&&(this._$AR(t&&t._$AB.nextSibling,r),e.length=r)}_$AR(i=this._$AA.nextSibling,e){for(this._$AP?.(!1,!0,e);i!==this._$AB;){let t=jo(i).nextSibling;jo(i).remove(),i=t}}setConnected(i){this._$AM===void 0&&(this._$Cv=i,this._$AP?.(i))}},Le=class{get tagName(){return this.element.tagName}get _$AU(){return this._$AM._$AU}constructor(i,e,t,r,s){this.type=1,this._$AH=x,this._$AN=void 0,this.element=i,this.name=e,this._$AM=r,this.options=s,t.length>2||t[0]!==""||t[1]!==""?(this._$AH=Array(t.length-1).fill(new String),this.strings=t):this._$AH=x}_$AI(i,e=this,t,r){let s=this.strings,n=!1;if(s===void 0)i=Re(this,i,e,0),n=!Ct(i)||i!==this._$AH&&i!==z,n&&(this._$AH=i);else{let a=i,l,d;for(i=s[0],l=0;l<s.length-1;l++)d=Re(this,a[t+l],e,l),d===z&&(d=this._$AH[l]),n||=!Ct(d)||d!==this._$AH[l],d===x?i=x:i!==x&&(i+=(d??"")+s[l+1]),this._$AH[l]=d}n&&!r&&this.j(i)}j(i){i===x?this.element.removeAttribute(this.name):this.element.setAttribute(this.name,i??"")}},Zt=class extends Le{constructor(){super(...arguments),this.type=3}j(i){this.element[this.name]=i===x?void 0:i}},Qt=class extends Le{constructor(){super(...arguments),this.type=4}j(i){this.element.toggleAttribute(this.name,!!i&&i!==x)}},Jt=class extends Le{constructor(i,e,t,r,s){super(i,e,t,r,s),this.type=5}_$AI(i,e=this){if((i=Re(this,i,e,0)??x)===z)return;let t=this._$AH,r=i===x&&t!==x||i.capture!==t.capture||i.once!==t.once||i.passive!==t.passive,s=i!==x&&(t===x||r);r&&this.element.removeEventListener(this.name,this,t),s&&this.element.addEventListener(this.name,this,i),this._$AH=i}handleEvent(i){typeof this._$AH=="function"?this._$AH.call(this.options?.host??this.element,i):this._$AH.handleEvent(i)}},ei=class{constructor(i,e,t){this.element=i,this.type=6,this._$AN=void 0,this._$AM=e,this.options=t}get _$AU(){return this._$AM._$AU}_$AI(i){Re(this,i)}},es={M:Ji,P:ce,A:er,C:1,L:Jo,R:Xt,D:Xo,V:Re,I:qe,H:Le,N:Qt,U:Jt,B:Zt,F:ei},wl=Qi.litHtmlPolyfillSupport;wl?.(St,qe),(Qi.litHtmlVersions??=[]).push("3.3.3");var U=(o,i,e)=>{let t=e?.renderBefore??i,r=t._$litPart$;if(r===void 0){let s=e?.renderBefore??null;t._$litPart$=r=new qe(i.insertBefore(wt(),s),s,void 0,e??{})}return r._$AI(o),r};var rr=globalThis,m=class extends he{constructor(){super(...arguments),this.renderOptions={host:this},this._$Do=void 0}createRenderRoot(){let i=super.createRenderRoot();return this.renderOptions.renderBefore??=i.firstChild,i}update(i){let e=this.render();this.hasUpdated||(this.renderOptions.isConnected=this.isConnected),super.update(i),this._$Do=U(e,this.renderRoot,this.renderOptions)}connectedCallback(){super.connectedCallback(),this._$Do?.setConnected(!0)}disconnectedCallback(){super.disconnectedCallback(),this._$Do?.setConnected(!1)}render(){return z}};m._$litElement$=!0,m.finalized=!0,rr.litElementHydrateSupport?.({LitElement:m});var Cl=rr.litElementPolyfillSupport;Cl?.({LitElement:m});(rr.litElementVersions??=[]).push("4.2.2");window.Vaadin||={};window.Vaadin.featureFlags||={};function Sl(o){return o.replace(/-[a-z]/gu,i=>i[1].toUpperCase())}var ue={};function _(o,i="25.4.1"){if(Object.defineProperty(o,"version",{get(){return i}}),o.experimental){let t=typeof o.experimental=="string"?o.experimental:`${Sl(o.is.split("-").slice(1).join("-"))}Component`;if(!window.Vaadin.featureFlags[t]&&!ue[t]){ue[t]=new Set,ue[t].add(o),Object.defineProperty(window.Vaadin.featureFlags,t,{get(){return ue[t].size===0},set(r){r&&ue[t].size>0&&(ue[t].forEach(s=>{customElements.define(s.is,s)}),ue[t].clear())}});return}else if(ue[t]){ue[t].add(o);return}}let e=customElements.get(o.is);if(!e)customElements.define(o.is,o);else{let t=e.version;t&&o.version&&t===o.version?console.warn(`The component ${o.is} has been loaded twice`):console.error(`Tried to define ${o.is} version ${o.version} when version ${e.version} is already in use. Something will probably break.`)}}var ts=function(){};var is=0,rs=0,Ge=[],or=!1;function El(){or=!1;let o=Ge.length;for(let i=0;i<o;i++){let e=Ge[i];if(e)try{e()}catch(t){setTimeout(()=>{throw t})}}Ge.splice(0,o),rs+=o}var B={after(o){return{run(i){return window.setTimeout(i,o)},cancel(i){window.clearTimeout(i)}}},run(o,i){return window.setTimeout(o,i)},cancel(o){window.clearTimeout(o)}};var G={run(o){return window.requestAnimationFrame(o)},cancel(o){window.cancelAnimationFrame(o)}};var ii={run(o){return window.requestIdleCallback?window.requestIdleCallback(o):window.setTimeout(o,16)},cancel(o){window.cancelIdleCallback?window.cancelIdleCallback(o):window.clearTimeout(o)}};var R={run(o){or||(or=!0,queueMicrotask(()=>El())),Ge.push(o);let i=is;return is+=1,i},cancel(o){let i=o-rs;if(i>=0){if(!Ge[i])throw new Error(`invalid async handle: ${o}`);Ge[i]=null}}};var Et=new Set,S=class o{static debounce(i,e,t){return i instanceof o?i._cancelAsync():i=new o,i.setConfig(e,t),i}constructor(){this._asyncModule=null,this._callback=null,this._timer=null}setConfig(i,e){this._asyncModule=i,this._callback=e,this._timer=this._asyncModule.run(()=>{this._timer=null,Et.delete(this),this._callback()})}cancel(){this.isActive()&&(this._cancelAsync(),Et.delete(this))}_cancelAsync(){this.isActive()&&(this._asyncModule.cancel(this._timer),this._timer=null)}flush(){this.isActive()&&(this.cancel(),this._callback())}isActive(){return this._timer!=null}};function ri(o){Et.add(o)}function Il(){let o=!!Et.size;return Et.forEach(i=>{try{i.flush()}catch(e){setTimeout(()=>{throw e})}}),o}var De=()=>{let o;do o=Il();while(o)};var pe=[];function sr(o,i,e=o.getAttribute("dir")){i?o.setAttribute("dir",i):e!=null&&o.removeAttribute("dir")}function nr(){return document.documentElement.getAttribute("dir")}function Al(){let o=nr();pe.forEach(i=>{sr(i,o)})}var kl=new MutationObserver(Al);kl.observe(document.documentElement,{attributes:!0,attributeFilter:["dir"]});var N=o=>class extends o{static get properties(){return{dir:{type:String,value:"",reflectToAttribute:!0,converter:{fromAttribute:e=>e||"",toAttribute:e=>e===""?null:e}}}}get __isRTL(){return this.getAttribute("dir")==="rtl"}connectedCallback(){super.connectedCallback(),(!this.hasAttribute("dir")||this.__restoreSubscription)&&(this.__subscribe(),sr(this,nr(),null))}attributeChangedCallback(e,t,r){if(super.attributeChangedCallback(e,t,r),e!=="dir")return;let s=nr(),n=r===s&&pe.indexOf(this)===-1,a=!r&&t&&pe.indexOf(this)===-1;n||a?(this.__subscribe(),sr(this,s,r)):r!==s&&t===s&&this.__unsubscribe()}disconnectedCallback(){super.disconnectedCallback(),this.__restoreSubscription=pe.includes(this),this.__unsubscribe()}_valueToNodeAttribute(e,t,r){r==="dir"&&t===""&&!e.hasAttribute("dir")||super._valueToNodeAttribute(e,t,r)}_attributeToProperty(e,t,r){e==="dir"&&!t?this.dir="":super._attributeToProperty(e,t,r)}__subscribe(){pe.includes(this)||pe.push(this)}__unsubscribe(){pe.includes(this)&&pe.splice(pe.indexOf(this),1)}};window.Vaadin||(window.Vaadin={});window.Vaadin.registrations||(window.Vaadin.registrations=[]);window.Vaadin.developmentModeCallback||(window.Vaadin.developmentModeCallback={});window.Vaadin.developmentModeCallback["vaadin-usage-statistics"]=function(){ts()};var ar,os=new Set,E=o=>class extends N(o){static _ensureRegistrations(){let{is:e}=this;if(e&&!os.has(e)){window.Vaadin.registrations.push(this),os.add(e);let t=window.Vaadin.developmentModeCallback;t&&(ar=S.debounce(ar,ii,()=>{t["vaadin-usage-statistics"]()}),ri(ar))}}constructor(){super(),document.doctype===null&&console.warn('Vaadin components require the "standards mode" declaration. Please add <!DOCTYPE html> to the HTML document.'),this.constructor._ensureRegistrations()}};var ss=new WeakMap;function Tl(o,i){let e=i;for(;e;){if(ss.get(e)===o)return!0;e=Object.getPrototypeOf(e)}return!1}function $(o){return i=>{if(Tl(o,i))return i;let e=o(i);return ss.set(e,o),e}}function X(o,i){return o.split(".").reduce((e,t)=>e?e[t]:void 0,i)}function ns(o,i,e){let t=o.split("."),r=t.pop(),s=t.reduce((n,a)=>n[a],e);s[r]=i}var lr={},Pl=/([A-Z])/gu;function as(o){return lr[o]||(lr[o]=o.replace(Pl,"-$1").toLowerCase()),lr[o]}function ls(o){return o[0].toUpperCase()+o.substring(1)}function dr(o){let[i,e]=o.split("("),t=e.replace(")","").split(",").map(r=>r.trim());return{method:i,observerProps:t}}function hr(o,i){return Object.prototype.hasOwnProperty.call(o,i)||(o[i]=new Map(o[i])),o[i]}var Ml=o=>{class i extends o{static enabledWarnings=[];static createProperty(t,r){[String,Boolean,Number,Array].includes(r)&&(r={type:r}),r?.reflectToAttribute&&(r.reflect=!0),super.createProperty(t,r)}static getOrCreateMap(t){return hr(this,t)}static finalize(){if(window.litIssuedWarnings&&(window.litIssuedWarnings.add("no-override-create-property"),window.litIssuedWarnings.add("no-override-get-property-descriptor")),super.finalize(),Array.isArray(this.observers)){let t=this.getOrCreateMap("__complexObservers");this.observers.forEach(r=>{let{method:s,observerProps:n}=dr(r);t.set(s,n)})}}static addCheckedInitializer(t){super.addInitializer(r=>{r instanceof this&&t(r)})}static getPropertyDescriptor(t,r,s){let n=super.getPropertyDescriptor(t,r,s),a=n;if(this.getOrCreateMap("__propKeys").set(t,r),s.sync&&(a={get:n.get,set(l){let d=this[t];Kt(l,d)&&(this[r]=l,this.requestUpdate(t,d,s),this.hasUpdated&&this.performUpdate())},configurable:!0,enumerable:!0}),s.readOnly){let l=a.set;this.addCheckedInitializer(d=>{d[`_set${ls(t)}`]=function(c){l.call(d,c)}}),a={get:a.get,set(){},configurable:!0,enumerable:!0}}if("value"in s&&this.addCheckedInitializer(l=>{let d=typeof s.value=="function"?s.value.call(l):s.value;s.readOnly?l[`_set${ls(t)}`](d):l[t]=d}),s.observer){let l=s.observer;this.getOrCreateMap("__observers").set(t,l),this.addCheckedInitializer(d=>{d[l]||console.warn(`observer method ${l} not defined`)})}if(s.notify){if(!this.__notifyProps)this.__notifyProps=new Set;else if(!this.hasOwnProperty("__notifyProps")){let l=this.__notifyProps;this.__notifyProps=new Set(l)}this.__notifyProps.add(t)}if(s.computed){let l=`__assignComputed${t}`,d=dr(s.computed);this.prototype[l]=function(...c){this[t]=this[d.method](...c)},this.getOrCreateMap("__computedObservers").set(l,d.observerProps)}return s.attribute||(s.attribute=as(t)),a}static get polylitConfig(){return{asyncFirstRender:!1}}connectedCallback(){super.connectedCallback();let{polylitConfig:t}=this.constructor;!this.hasUpdated&&!t.asyncFirstRender&&this.performUpdate()}firstUpdated(){super.firstUpdated(),this.$||(this.$={}),this.renderRoot.querySelectorAll("[id]").forEach(t=>{this.$[t.id]=t})}ready(){}willUpdate(t){this.constructor.__computedObservers&&this.__runComplexObservers(t,this.constructor.__computedObservers)}updated(t){let r=this.__isReadyInvoked;this.__isReadyInvoked=!0,this.constructor.__observers&&this.__runObservers(t,this.constructor.__observers),this.constructor.__complexObservers&&this.__runComplexObservers(t,this.constructor.__complexObservers),this.__dynamicPropertyObservers&&this.__runDynamicObservers(t,this.__dynamicPropertyObservers),this.__dynamicMethodObservers&&this.__runComplexObservers(t,this.__dynamicMethodObservers),this.constructor.__notifyProps&&this.__runNotifyProps(t,this.constructor.__notifyProps),r||this.ready()}setProperties(t){Object.entries(t).forEach(([r,s])=>{let n=this.constructor.__propKeys.get(r),a=this[n];this[n]=s,this.requestUpdate(r,a)}),this.hasUpdated&&this.performUpdate()}_createMethodObserver(t){let r=hr(this,"__dynamicMethodObservers"),{method:s,observerProps:n}=dr(t);r.set(s,n)}_createPropertyObserver(t,r){hr(this,"__dynamicPropertyObservers").set(r,t)}__runComplexObservers(t,r){r.forEach((s,n)=>{s.some(a=>t.has(a))&&(this[n]?this[n](...s.map(a=>this[a])):console.warn(`observer method ${n} not defined`))})}__runDynamicObservers(t,r){r.forEach((s,n)=>{t.has(s)&&this[n]&&this[n](this[s],t.get(s))})}__runObservers(t,r){t.forEach((s,n)=>{let a=r.get(n);a!==void 0&&this[a]&&this[a](this[n],s)})}__runNotifyProps(t,r){t.forEach((s,n)=>{r.has(n)&&this.dispatchEvent(new CustomEvent(`${as(n)}-changed`,{detail:{value:this[n]}}))})}_get(t,r){return X(t,r)}_set(t,r,s){ns(t,r,s)}}return i},g=$(Ml);function ye(o){try{CSS.registerProperty(o)}catch(i){if(i instanceof DOMException&&i.name==="InvalidModificationError")console.warn(`The CSS property ${o.name} has already been registered.`);else throw i}}var ds=(o,...i)=>{let e=document.createElement("style");e.id=o,e.textContent=i.map(t=>t.toString()).join(`
`),document.head.insertAdjacentElement("afterbegin",e)};var oi=class o extends EventTarget{#e;#t=new Set;#i;#r=!1;constructor(i){super(),this.#e=i,this.#i=new CSSStyleSheet}#s(i){let{propertyName:e}=i;this.#t.has(e)&&this.dispatchEvent(new CustomEvent("property-changed",{detail:{propertyName:e}}))}observe(i){this.connect(),!this.#t.has(i)&&(this.#t.add(i),this.#i.replaceSync(`
      :root::before, :host::before {
        content: '' !important;
        position: absolute !important;
        top: -9999px !important;
        left: -9999px !important;
        visibility: hidden !important;
        transition: 1ms allow-discrete step-end !important;
        transition-property: ${[...this.#t].join(", ")} !important;
      }
    `))}connect(){this.#r||(this.#e.adoptedStyleSheets.unshift(this.#i),this.#o.addEventListener("transitionstart",i=>this.#s(i)),this.#o.addEventListener("transitionend",i=>this.#s(i)),this.#r=!0)}disconnect(){this.#t.clear(),this.#e.adoptedStyleSheets=this.#e.adoptedStyleSheets.filter(i=>i!==this.#i),this.#o.removeEventListener("transitionstart",this.#s),this.#o.removeEventListener("transitionend",this.#s),this.#r=!1}get#o(){return this.#e.documentElement??this.#e.host}static for(i){return i.__cssPropertyObserver||=new o(i),i.__cssPropertyObserver}};function $l(o){let{baseStyles:i,themeStyles:e,elementStyles:t,lumoInjector:r}=o.constructor,s=o.__lumoStyleSheet;return s?[...r.includeBaseStyles?i??t:[],s,...e??[]]:t}function cr(o){qt(o.shadowRoot,$l(o))}function ur(o,i){o.__lumoStyleSheet=i,cr(o)}function si(o){o.__lumoStyleSheet=void 0,cr(o)}var hs=new Set;function pr(o){hs.has(o)||(hs.add(o),console.warn(o))}var cs=new WeakMap;function us(o){try{return o.media.mediaText}catch{return pr('[LumoInjector] Browser denied to access property "mediaText" for some CSS rules, so they were skipped.'),""}}function zl(o){try{return o.cssRules}catch{return pr('[LumoInjector] Browser denied to access property "cssRules" for some CSS stylesheets, so they were skipped.'),[]}}function ps(o,i={tags:new Map,modules:new Map}){for(let e of zl(o)){if(e instanceof CSSImportRule){let t=us(e);t.startsWith("lumo_")?i.modules.set(t,[...e.styleSheet.cssRules]):ps(e.styleSheet,i);continue}if(e instanceof CSSMediaRule){let t=us(e);t.startsWith("lumo_")&&i.modules.set(t,[...e.cssRules]);continue}if(e instanceof CSSStyleRule&&e.cssText.includes("-inject")){for(let t of e.style){let r=t.match(/^--_lumo-(.*)-inject-modules$/u)?.[1];if(!r)continue;let s=e.style.getPropertyValue(t);i.tags.set(r,s.split(",").map(n=>n.trim().replace(/'|"/gu,"")))}continue}}return i}function fs(o){let i=new Map,e=new Map;for(let t of o){let r=cs.get(t);r||(r=ps(t),cs.set(t,r)),i=new Map([...i,...r.tags]),e=new Map([...e,...r.modules])}return{tags:i,modules:e}}function fr(o){return`--_lumo-${o.is}-inject`}var ni=class{#e;#t;#i=new Map;#r=new Map;constructor(i=document){this.#e=i,this.handlePropertyChange=this.handlePropertyChange.bind(this),this.#t=oi.for(i),this.#t.addEventListener("property-changed",this.handlePropertyChange)}disconnect(){this.#t.removeEventListener("property-changed",this.handlePropertyChange),this.#i.clear(),this.#r.values().forEach(i=>i.forEach(si))}forceUpdate(){for(let i of this.#i.keys())this.#o(i)}componentConnected(i){let{lumoInjector:e}=i.constructor,{is:t}=e;this.#r.set(t,this.#r.get(t)??new Set),this.#r.get(t).add(i);let r=this.#i.get(t);if(r){r.cssRules.length>0&&ur(i,r);return}this.#s(t);let s=fr(e);this.#t.observe(s)}componentDisconnected(i){let{is:e}=i.constructor.lumoInjector;this.#r.get(e)?.delete(i),si(i)}handlePropertyChange(i){let{propertyName:e}=i.detail,t=e.match(/^--_lumo-(.*)-inject$/u)?.[1];t&&this.#o(t)}#s(i){this.#i.set(i,new CSSStyleSheet),this.#o(i)}#o(i){let{tags:e,modules:t}=fs(this.#a),r=(e.get(i)??[]).flatMap(n=>t.get(n)??[]).map(n=>n.cssText).join(`
`),s=this.#i.get(i);s.replaceSync(r),this.#r.get(i)?.forEach(n=>{r?ur(n,s):si(n)})}get#a(){let i=new Set;for(let e of[this.#e,document])i=i.union(new Set(e.styleSheets)),i=i.union(new Set(e.adoptedStyleSheets));return[...i]}};var ms=new Set;function _s(o){let i=o.getRootNode();return i.host&&i.host.constructor.version?_s(i.host):i}var y=o=>class extends o{static finalize(){super.finalize();let e=fr(this.lumoInjector);this.is&&!ms.has(e)&&(ms.add(e),ye({name:e,syntax:"<number>",inherits:!0,initialValue:"0"}))}static get lumoInjector(){return{is:this.is,includeBaseStyles:!1}}connectedCallback(){super.connectedCallback();let e=_s(this);e.__lumoInjectorDisabled||this.isConnected&&(e.__lumoInjector||=new ni(e),this.__lumoInjector=e.__lumoInjector,this.__lumoInjector.componentConnected(this))}disconnectedCallback(){super.disconnectedCallback(),this.__lumoInjector&&(this.__lumoInjector.componentDisconnected(this),this.__lumoInjector=void 0)}};var Ke=o=>class extends o{static get properties(){return{_theme:{type:String,readOnly:!0}}}static get observedAttributes(){return[...super.observedAttributes,"theme"]}attributeChangedCallback(e,t,r){super.attributeChangedCallback(e,t,r),e==="theme"&&this._set_theme(r)}};var mr=[],Ol=new Set,Rl=new Set;function Ll(o){return o&&Object.prototype.hasOwnProperty.call(o,"__themes")}function Dl(o,i){return(o||"").split(" ").some(e=>new RegExp(`^${e.split("*").join(".*")}$`,"u").test(i))}function Fl(o){return o.map(i=>i.cssText).join(`
`)}var Bl="vaadin-themable-mixin-style";function Nl(o,i){let e=document.createElement("style");e.id=Bl,e.textContent=Fl(o),i.content.appendChild(e)}function Hl(o=""){let i=0;return o.startsWith("lumo-")||o.startsWith("material-")?i=1:o.startsWith("vaadin-")&&(i=2),i}function gs(o){let i=[];return o.include&&[].concat(o.include).forEach(e=>{let t=mr.find(r=>r.moduleId===e);t?i.push(...gs(t),...t.styles):console.warn(`Included moduleId ${e} not found in style registry`)},o.styles),i}function Vl(o){let i=`${o}-default-theme`,e=mr.filter(t=>t.moduleId!==i&&Dl(t.themeFor,o)).map(t=>({...t,styles:[...gs(t),...t.styles],includePriority:Hl(t.moduleId)})).sort((t,r)=>r.includePriority-t.includePriority);return e.length>0?e:mr.filter(t=>t.moduleId===i)}var w=o=>class extends Ke(o){constructor(){super(),Ol.add(new WeakRef(this))}static finalize(){if(super.finalize(),this.is&&Rl.add(this.is),this.elementStyles)return;let e=this.prototype._template;!e||Ll(this)||Nl(this.getStylesForThis(),e)}static finalizeStyles(e){return this.baseStyles=e?[e].flat(1/0):[],this.themeStyles=this.getStylesForThis(),[...this.baseStyles,...this.themeStyles]}static getStylesForThis(){let e=o.__themes||[],t=Object.getPrototypeOf(this.prototype),r=(t?t.constructor.__themes:[])||[];this.__themes=[...e,...r,...Vl(this.is)];let s=this.__themes.flatMap(n=>n.styles);return s.filter((n,a)=>a===s.lastIndexOf(n))}};["--vaadin-text-color","--vaadin-text-color-disabled","--vaadin-text-color-secondary","--vaadin-border-color","--vaadin-border-color-secondary","--vaadin-background-color"].forEach(o=>{ye({name:o,syntax:"<color>",inherits:!0,initialValue:"transparent"})});ds("vaadin-base",u`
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
  `);var vs=u`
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
`;var Ye=new WeakMap,ai=new WeakMap,li={},_r=0,bs=o=>o?.nodeType===Node.ELEMENT_NODE,gr=(...o)=>{console.error(`Error: ${o.join(" ")}. Skip setting aria-hidden.`)},jl=(o,i)=>bs(o)?i.map(e=>{if(!bs(e))return gr(e,"is not a valid element"),null;let t=e;for(;t&&t!==o;){if(o.contains(t))return e;t=t.getRootNode().host}return gr(e,"is not contained inside",o),null}).filter(e=>!!e):(gr(o,"is not a valid element"),[]),Ul=(o,i,e,t)=>{let r=jl(i,Array.isArray(o)?o:[o]);li[e]||(li[e]=new WeakMap);let s=li[e],n=[],a=new Set,l=new Set(r),d=h=>{if(!h||a.has(h))return;a.add(h);let f=h.assignedSlot;f&&d(f),d(h.parentNode||h.host)};r.forEach(d);let c=h=>{if(!h||l.has(h))return;let f=h.shadowRoot;(f?[...h.children,...f.children]:[...h.children]).forEach(C=>{if(!["template","script","style"].includes(C.localName))if(a.has(C))c(C);else{let I=C.getAttribute(t),V=I!==null&&I!=="false",F=(Ye.get(C)||0)+1,A=(s.get(C)||0)+1;Ye.set(C,F),s.set(C,A),n.push(C),F===1&&V&&ai.set(C,!0),A===1&&C.setAttribute(e,"true"),V||C.setAttribute(t,"true")}})};return c(i),a.clear(),_r+=1,()=>{n.forEach(h=>{let f=Ye.get(h)-1,b=s.get(h)-1;Ye.set(h,f),s.set(h,b),f||(ai.has(h)?ai.delete(h):h.removeAttribute(t)),b||h.removeAttribute(e)}),_r-=1,_r||(Ye=new WeakMap,Ye=new WeakMap,ai=new WeakMap,li={})}},ys=(o,i=document.body,e="data-aria-hidden")=>{let t=Array.from(Array.isArray(o)?o:[o]);return i&&t.push(...Array.from(i.querySelectorAll("[aria-live]"))),Ul(t,i,e,"aria-hidden")};var Ic="inert"in HTMLElement.prototype;var di=class{#e=null;constructor(i,e){this.host=i,this.callback=typeof e=="function"?e:()=>i}showModal(){let i=this.callback();this.#e=ys(i)}close(){this.#e&&(this.#e(),this.#e=null)}};var br=!1;window.addEventListener("keydown",()=>{br=!0},{capture:!0});window.addEventListener("mousedown",()=>{br=!1},{capture:!0});function It(){let o=document.activeElement||document.body;for(;o.shadowRoot&&o.shadowRoot.activeElement;)o=o.shadowRoot.activeElement;return o}function K(){return br}function xs(o){let i=o.style;if(i.visibility==="hidden"||i.display==="none")return!0;let e=window.getComputedStyle(o);return e.visibility==="hidden"||e.display==="none"}function Wl(o,i){let e=Math.max(o.tabIndex,0),t=Math.max(i.tabIndex,0);return e===0||t===0?t>e:e>t}function ql(o,i){let e=[];for(;o.length>0&&i.length>0;)Wl(o[0],i[0])?e.push(i.shift()):e.push(o.shift());return e.concat(o,i)}function vr(o){let i=o.length;if(i<2)return o;let e=Math.ceil(i/2),t=vr(o.slice(0,e)),r=vr(o.slice(e));return ql(t,r)}function fe(o){return o.checkVisibility?!o.checkVisibility({visibilityProperty:!0}):o.offsetParent===null&&o.clientWidth===0&&o.clientHeight===0?!0:xs(o)}function At(o){return o.matches("input, select, textarea, button, object")?o.matches(":not([disabled])"):o.matches("a[href], area[href], iframe, [tabindex], [contentEditable]")}function Z(o){return o.getRootNode().activeElement===o}function Gl(o){if(!At(o))return-1;let i=o.getAttribute("tabindex")||0;return Number(i)}function ws(o,i){if(o.nodeType!==Node.ELEMENT_NODE||xs(o))return!1;let e=o,t=Gl(e),r=t>0;t>=0&&i.push(e);let s;return e.localName==="slot"?s=e.assignedNodes({flatten:!0}):s=(e.shadowRoot||e).children,[...s].forEach(n=>{r=ws(n,i)||r}),r}function hi(o){let i=[];return ws(o,i)?vr(i):i}var yr=[];var Xe=class{trapNode=null;constructor(i){this.host=i}get#e(){return hi(this.trapNode)}get#t(){let i=this.#e;return i.indexOf(i.filter(Z).pop())}hostConnected(){document.addEventListener("keydown",this.#i)}hostDisconnected(){document.removeEventListener("keydown",this.#i)}trapFocus(i){if(this.trapNode=i,this.#e.length===0)throw this.trapNode=null,new Error("The trap node should have at least one focusable descendant or be focusable itself.");yr.push(this),this.#t===-1&&this.#e[0].focus({focusVisible:K()})}releaseFocus(){this.trapNode=null,yr.pop()}#i=i=>{if(this.trapNode&&this===Array.from(yr).pop()&&i.key==="Tab"){if(i.defaultPrevented)return;i.preventDefault();let e=i.shiftKey;this.#r(e)}};#r(i=!1){let e=this.#e,t=i?-1:1,r=this.#t,s=(e.length+r+t)%e.length,n=e[s];n.focus({focusVisible:!0}),n.localName==="input"&&n.select()}};var Kl=["__proto__","constructor","prototype"],ci=o=>{if(!o||typeof o!="object")return!1;let i=Object.getPrototypeOf(o);return i===Object.prototype||i===null};function Cs(o,i,e){return!ci(o)||!ci(i)||Object.keys(i).forEach(t=>{if(Kl.includes(t))return;let r=i[t];if(ci(r)){if(!Object.hasOwn(o,t)||!ci(o[t])){if(e&&Object.hasOwn(o,t)&&o[t])return;o[t]={}}Cs(o[t],r,e)}else e&&Array.isArray(r)?o[t]=[...r]:(!e||r!=null)&&(o[t]=r)}),o}function Ss(o,...i){return i.forEach(e=>Cs(o,e,!0)),o}var xe=o=>class extends o{static get properties(){return{i18n:{type:Object},__effectiveI18n:{type:Object,sync:!0}}}static get defaultI18n(){return{}}constructor(){super(),this.__updateEffectiveI18n()}get i18n(){return this.__customI18n}set i18n(e){e!==this.__customI18n&&(this.__customI18n=e,this.__updateEffectiveI18n())}__updateEffectiveI18n(){this.__effectiveI18n=Ss({},this.constructor.defaultI18n,this.__customI18n)}};var Yl={drawer:"Drawer"},Es=o=>class extends xe(o){static get properties(){return{primarySection:{type:String,value:"navbar",notify:!0,reflectToAttribute:!0,observer:"__primarySectionChanged",sync:!0},drawerOpened:{type:Boolean,notify:!0,value:!0,reflectToAttribute:!0,observer:"__drawerOpenedChanged",sync:!0},overlay:{type:Boolean,notify:!0,readOnly:!0,value:!1,reflectToAttribute:!0,observer:"__overlayChanged",sync:!0},closeDrawerOn:{type:String,value:"vaadin-router-location-changed",observer:"_closeDrawerOnChanged"}}}static get observers(){return["__i18nChanged(__effectiveI18n)"]}static get defaultI18n(){return Yl}static dispatchCloseOverlayDrawerEvent(){window.dispatchEvent(new CustomEvent("close-overlay-drawer"))}get i18n(){return super.i18n}set i18n(e){super.i18n=e}constructor(){super(),this.__drawerToggleClickListener=this._drawerToggleClick.bind(this),this.__onDrawerKeyDown=this.__onDrawerKeyDown.bind(this),this.__closeOverlayDrawerListener=this.__closeOverlayDrawer.bind(this),this.__trapFocusInDrawer=this.__trapFocusInDrawer.bind(this),this.__releaseFocusFromDrawer=this.__releaseFocusFromDrawer.bind(this),this.__ariaModalController=new di(this,()=>[...this.querySelectorAll('vaadin-drawer-toggle, [slot="drawer"]')]),this.__focusTrapController=new Xe(this)}connectedCallback(){super.connectedCallback(),this.__resizeObserver=new ResizeObserver(e=>this.__onResize(e)),this.__resizeObserver.observe(this),this.__resizeObserver.observe(this.$.drawer),this.__resizeObserver.observe(this.$.navbarTop),this.__resizeObserver.observe(this.$.navbarBottom),this.addEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.addEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.addEventListener("keydown",this.__onDrawerKeyDown)}ready(){super.ready(),this.addController(this.__focusTrapController),this.__setAriaExpanded(),this.__updateDrawerSize(),this._blockAnimationUntilAfterNextRender();let{overlayMode:e,touchOptimized:t}=this.__readCSSState();this.__setOverlayMode(e),this.__setTouchOptimized(t);let{drawerOffsetSize:r,navbarTopOffsetSize:s,navbarBottomOffsetSize:n}=this.__readCSSState();this.__setDrawerOffsetSize(r),this.__setNavbarTopOffsetSize(s),this.__setNavbarBottomOffsetSize(n),this.$.drawer.addEventListener("transitionstart",()=>{this.__isDrawerAnimating=!0}),this.$.drawer.addEventListener("transitionend",()=>{this.__isDrawerAnimating=!1,this.__scheduleResize(this.$.drawer)})}disconnectedCallback(){super.disconnectedCallback(),this.__resizeObserver.disconnect(),this.removeEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.removeEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.removeEventListener("keydown",this.__onDrawerKeyDown)}__onNavbarSlotChange(){let{touchOptimized:e}=this.__readCSSState();this.__setTouchOptimized(e),this.toggleAttribute("has-navbar",!!this.querySelector('[slot="navbar"]'));let{navbarTopOffsetSize:t,navbarBottomOffsetSize:r}=this.__readCSSState();this.__setNavbarTopOffsetSize(t),this.__setNavbarBottomOffsetSize(r)}__onDrawerSlotChange(){this.__updateDrawerSize(),this.toggleAttribute("has-drawer",!!this.querySelector('[slot="drawer"]'));let{drawerOffsetSize:e}=this.__readCSSState();this.__setDrawerOffsetSize(e)}__onResize(e){cancelAnimationFrame(this.__resizeRaf);let t=e.some(({target:h})=>h===this),r=e.some(({target:h})=>[this.$.navbarTop,this.$.navbarBottom].includes(h)),{overlayMode:s,touchOptimized:n,drawerOffsetSize:a,navbarTopOffsetSize:l,navbarBottomOffsetSize:d}=this.__readCSSState(),c=this.__isDrawerAnimating;this.__resizeRaf=requestAnimationFrame(()=>{t&&(this._blockAnimationUntilAfterNextRender(),this.__setOverlayMode(s)),(t||r)&&this.__setTouchOptimized(n),c||(this.__setDrawerOffsetSize(a),this.__setNavbarTopOffsetSize(l),this.__setNavbarBottomOffsetSize(d))})}__primarySectionChanged(e){["navbar","drawer"].includes(e)||(this.primarySection="navbar")}__drawerOpenedChanged(e,t){this.overlay&&(e?this.__trapFocusInDrawer():t&&this.__releaseFocusFromDrawer()),this.__setAriaExpanded()}__overlayChanged(e,t){t&&this.__restoreFocus()}__i18nChanged(){this.__updateDrawerAriaAttributes()}_drawerToggleClick(e){e.stopPropagation(),this.drawerOpened=!this.drawerOpened}__closeOverlayDrawer(){this.overlay&&(this.drawerOpened=!1)}__setAriaExpanded(){let e=this.querySelector("vaadin-drawer-toggle");e&&e.setAttribute("aria-expanded",this.drawerOpened)}__updateDrawerSize(){this.querySelectorAll("[slot=drawer]").length===0?(this.$.drawer.setAttribute("hidden",""),this.style.setProperty("--_vaadin-app-layout-drawer-width",0)):(this.$.drawer.removeAttribute("hidden"),this.style.removeProperty("--_vaadin-app-layout-drawer-width"))}__setDrawerOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-drawer-offset-size",`${e}px`)}__setNavbarTopOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size",`${e}px`)}__setNavbarBottomOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size-bottom",`${e}px`)}__setOverlayMode(e){!this.overlay&&e&&(this._drawerStateSaved=this.drawerOpened,this.drawerOpened=!1),this._setOverlay(e),!this.overlay&&this._drawerStateSaved&&(this.drawerOpened=this._drawerStateSaved,this._drawerStateSaved=null),this.__updateDrawerAriaAttributes()}__updateDrawerAriaAttributes(){let e=this.$.drawer;this.overlay?(e.setAttribute("role","dialog"),e.setAttribute("aria-modal","true"),e.setAttribute("aria-label",this.__effectiveI18n.drawer)):(e.removeAttribute("role"),e.removeAttribute("aria-modal"),e.removeAttribute("aria-label"))}__drawerTransitionComplete(){return Promise.all(this.$.drawer.getAnimations().map(e=>e.finished))}async __trapFocusInDrawer(){await this.__drawerTransitionComplete(),this.drawerOpened&&(this.$.drawer.setAttribute("tabindex","0"),this.__ariaModalController.showModal(),this.__focusTrapController.trapFocus(this.$.drawer))}async __releaseFocusFromDrawer(){if(await this.__drawerTransitionComplete(),this.drawerOpened)return;this.__restoreFocus();let e=this.querySelector("vaadin-drawer-toggle");e&&e.focus({focusVisible:K()})}__restoreFocus(){this.__ariaModalController.close(),this.__focusTrapController.releaseFocus(),this.$.drawer.removeAttribute("tabindex")}__onDrawerKeyDown(e){e.key==="Escape"&&this.overlay&&(this.drawerOpened=!1)}_closeDrawerOnChanged(e,t){t&&window.removeEventListener(t,this.__closeOverlayDrawerListener),e&&window.addEventListener(e,this.__closeOverlayDrawerListener)}_onBackdropClick(e){e.currentTarget.style.removeProperty("pointer-events"),this._close()}_onBackdropTouchend(e){if(e.preventDefault(),navigator.standalone){let t=e.currentTarget;t.style.pointerEvents="auto",setTimeout(()=>t.style.removeProperty("pointer-events"),400)}this._close()}_close(){this.drawerOpened=!1}_getCustomPropertyValue(e){return(getComputedStyle(this).getPropertyValue(e)||"").trim().toLowerCase()}__setTouchOptimized(e){let t=this.querySelectorAll('[slot*="navbar"]');t.length>0&&Array.from(t).forEach(n=>{n.getAttribute("slot").indexOf("touch-optimized")>-1&&(n.__touchOptimized=!0),e&&n.__touchOptimized?n.setAttribute("slot","navbar-bottom"):n.setAttribute("slot","navbar")});let r=this.$.navbarTop.querySelector("[name=navbar]").assignedNodes().length>0;this.$.navbarTop.toggleAttribute("hidden",!r);let s=this.$.navbarBottom.querySelector("[name=navbar-bottom]").assignedNodes().length>0;this.$.navbarBottom.toggleAttribute("hidden",!s)}_blockAnimationUntilAfterNextRender(){this.setAttribute("no-anim",""),this.__debounceAnimation=S.debounce(this.__debounceAnimation,G,()=>{setTimeout(()=>{this.removeAttribute("no-anim")})})}__scheduleResize(e){this.__resizeObserver.unobserve(e),this.__resizeObserver.observe(e)}__readCSSState(){return{overlayMode:this._getCustomPropertyValue("--vaadin-app-layout-drawer-overlay")==="true",touchOptimized:this._getCustomPropertyValue("--vaadin-app-layout-touch-optimized")==="true",drawerOffsetSize:this.$.drawer.getBoundingClientRect().width,navbarTopOffsetSize:this.$.navbarTop.getBoundingClientRect().height,navbarBottomOffsetSize:this.$.navbarBottom.getBoundingClientRect().height}}};var xr=class extends Es(E(w(g(y(m))))){static get is(){return"vaadin-app-layout"}static get styles(){return vs}render(){return p`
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
    `}};_(xr);var ui=u`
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
`;var Xl=!1,Zl=o=>o,Ir=typeof document.head.style.touchAction=="string",Sr="__polymerGestures",wr="__polymerGesturesHandled",Er="__polymerGesturesTouchAction",Is=25,As=5,Ql=2,Jl=["mousedown","mousemove","mouseup","click"],ed=[0,1,4,2],td=(function(){try{return new MouseEvent("test",{buttons:1}).buttons===1}catch{return!1}})();function Ar(o){return Jl.indexOf(o)>-1}var Ps=!1;(function(){try{let o=Object.defineProperty({},"passive",{get(){Ps=!0}});window.addEventListener("test",null,o),window.removeEventListener("test",null,o)}catch{}})();function id(o){if(!(Ar(o)||o==="touchend")&&Ir&&Ps&&Xl)return{passive:!0}}var rd=navigator.userAgent.match(/iP(?:[oa]d|hone)|Android/u),od={button:!0,command:!0,fieldset:!0,input:!0,keygen:!0,optgroup:!0,option:!0,select:!0,textarea:!0};function Be(o){let i=o.type;if(!Ar(i))return!1;if(i==="mousemove"){let t=o.buttons??1;return o instanceof window.MouseEvent&&!td&&(t=ed[o.which]||0),!!(t&1)}return(o.button??0)===0}function sd(o){if(o.type==="click"){if(o.detail===0)return!0;let i=we(o);if(!i.nodeType||i.nodeType!==Node.ELEMENT_NODE)return!0;let e=i.getBoundingClientRect(),t=o.pageX,r=o.pageY;return!(t>=e.left&&t<=e.right&&r>=e.top&&r<=e.bottom)}return!1}var me={mouse:{target:null,mouseIgnoreJob:null},touch:{x:0,y:0,id:-1,scrollDecided:!1}};function nd(o){let i="auto",e=$s(o);for(let t=0,r;t<e.length;t++)if(r=e[t],r[Er]){i=r[Er];break}return i}function Ms(o,i,e){o.movefn=i,o.upfn=e,document.addEventListener("mousemove",i),document.addEventListener("mouseup",e)}function Ze(o){document.removeEventListener("mousemove",o.movefn),document.removeEventListener("mouseup",o.upfn),o.movefn=null,o.upfn=null}var $s=window.ShadyDOM&&window.ShadyDOM.noPatch?window.ShadyDOM.composedPath:o=>o.composedPath&&o.composedPath()||[],kr={},Fe=[];function ad(o,i){let e=document.elementFromPoint(o,i),t=e;for(;t?.shadowRoot&&!window.ShadyDOM;){let r=t;if(t=t.shadowRoot.elementFromPoint(o,i),r===t)break;t&&(e=t)}return e}function we(o){let i=$s(o);return i.length>0?i[0]:o.target}function ld(o){let i=o.type,t=o.currentTarget[Sr];if(!t)return;let r=t[i];if(!r)return;if(!o[wr]&&(o[wr]={},i.startsWith("touch"))){let n=o.changedTouches[0];if(i==="touchstart"&&o.touches.length===1&&(me.touch.id=n.identifier),me.touch.id!==n.identifier)return;Ir||(i==="touchstart"||i==="touchmove")&&dd(o)}let s=o[wr];if(!s.skip){for(let n=0,a;n<Fe.length;n++)a=Fe[n],r[a.name]&&!s[a.name]&&a.flow&&a.flow.start.indexOf(o.type)>-1&&a.reset&&a.reset();for(let n=0,a;n<Fe.length;n++)a=Fe[n],r[a.name]&&!s[a.name]&&(s[a.name]=!0,a[i](o))}}function dd(o){let i=o.changedTouches[0],e=o.type;if(e==="touchstart")me.touch.x=i.clientX,me.touch.y=i.clientY,me.touch.scrollDecided=!1;else if(e==="touchmove"){if(me.touch.scrollDecided)return;me.touch.scrollDecided=!0;let t=nd(o),r=!1,s=Math.abs(me.touch.x-i.clientX),n=Math.abs(me.touch.y-i.clientY);o.cancelable&&(t==="none"?r=!0:t==="pan-x"?r=n>s:t==="pan-y"&&(r=s>n)),r?o.preventDefault():pi("track")}}function Ne(o,i,e){return kr[i]?(hd(o,i,e),!0):!1}function hd(o,i,e){let t=kr[i],r=t.deps,s=t.name,n=o[Sr];n||(o[Sr]=n={});for(let a=0,l,d;a<r.length;a++)l=r[a],!(rd&&Ar(l)&&l!=="click")&&(d=n[l],d||(n[l]=d={_count:0}),d._count===0&&o.addEventListener(l,ld,id(l)),d[s]=(d[s]||0)+1,d._count=(d._count||0)+1);o.addEventListener(i,e),t.touchAction&&fi(o,t.touchAction)}function Tr(o){Fe.push(o),o.emits.forEach(i=>{kr[i]=o})}function cd(o){for(let i=0,e;i<Fe.length;i++){e=Fe[i];for(let t=0,r;t<e.emits.length;t++)if(r=e.emits[t],r===o)return e}return null}function fi(o,i){Ir&&o instanceof HTMLElement&&R.run(()=>{o.style.touchAction=i}),o[Er]=i}function Pr(o,i,e){let t=new Event(i,{bubbles:!0,cancelable:!0,composed:!0});if(t.detail=e,Zl(o).dispatchEvent(t),t.defaultPrevented){let r=e.preventer||e.sourceEvent;r?.preventDefault&&r.preventDefault()}}function pi(o){let i=cd(o);i.info&&(i.info.prevent=!0)}Tr({name:"downup",deps:["mousedown","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["down","up"],info:{movefn:null,upfn:null},reset(){Ze(this.info)},mousedown(o){if(!Be(o))return;let i=we(o),e=this,t=s=>{Be(s)||(kt("up",i,s),Ze(e.info))},r=s=>{Be(s)&&kt("up",i,s),Ze(e.info)};Ms(this.info,t,r),kt("down",i,o)},touchstart(o){kt("down",we(o),o.changedTouches[0],o)},touchend(o){kt("up",we(o),o.changedTouches[0],o)}});function kt(o,i,e,t){i&&Pr(i,o,{x:e.clientX,y:e.clientY,sourceEvent:e,preventer:t,prevent(r){return pi(r)}})}Tr({name:"track",touchAction:"none",deps:["mousedown","touchstart","touchmove","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["track"],info:{x:0,y:0,state:"start",started:!1,moves:[],addMove(o){this.moves.length>Ql&&this.moves.shift(),this.moves.push(o)},movefn:null,upfn:null,prevent:!1},reset(){this.info.state="start",this.info.started=!1,this.info.moves=[],this.info.x=0,this.info.y=0,this.info.prevent=!1,Ze(this.info)},mousedown(o){if(!Be(o))return;let i=we(o),e=this,t=s=>{let n=s.clientX,a=s.clientY;ks(e.info,n,a)&&(e.info.state=e.info.started?s.type==="mouseup"?"end":"track":"start",e.info.state==="start"&&pi("tap"),e.info.addMove({x:n,y:a}),Be(s)||(e.info.state="end",Ze(e.info)),i&&Cr(e.info,i,s),e.info.started=!0)},r=s=>{e.info.started&&t(s),Ze(e.info)};Ms(this.info,t,r),this.info.x=o.clientX,this.info.y=o.clientY},touchstart(o){let i=o.changedTouches[0];this.info.x=i.clientX,this.info.y=i.clientY},touchmove(o){let i=we(o),e=o.changedTouches[0],t=e.clientX,r=e.clientY;ks(this.info,t,r)&&(this.info.state==="start"&&pi("tap"),this.info.addMove({x:t,y:r}),Cr(this.info,i,e),this.info.state="track",this.info.started=!0)},touchend(o){let i=we(o),e=o.changedTouches[0];this.info.started&&(this.info.state="end",this.info.addMove({x:e.clientX,y:e.clientY}),Cr(this.info,i,e))}});function ks(o,i,e){if(o.prevent)return!1;if(o.started)return!0;let t=Math.abs(o.x-i),r=Math.abs(o.y-e);return t>=As||r>=As}function Cr(o,i,e){if(!i)return;let t=o.moves.at(-2),r=o.moves.at(-1),s=r.x-o.x,n=r.y-o.y,a,l=0;t&&(a=r.x-t.x,l=r.y-t.y),Pr(i,"track",{state:o.state,x:e.clientX,y:e.clientY,dx:s,dy:n,ddx:a,ddy:l,sourceEvent:e,hover(){return ad(e.clientX,e.clientY)}})}Tr({name:"tap",deps:["mousedown","click","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["click","touchend"]},emits:["tap"],info:{x:NaN,y:NaN,prevent:!1},reset(){this.info.x=NaN,this.info.y=NaN,this.info.prevent=!1},mousedown(o){Be(o)&&(this.info.x=o.clientX,this.info.y=o.clientY)},click(o){Be(o)&&Ts(this.info,o)},touchstart(o){let i=o.changedTouches[0];this.info.x=i.clientX,this.info.y=i.clientY},touchend(o){Ts(this.info,o.changedTouches[0],o)}});function Ts(o,i,e){let t=Math.abs(i.clientX-o.x),r=Math.abs(i.clientY-o.y),s=we(e||i);!s||od[s.localName]&&s.hasAttribute("disabled")||(isNaN(t)||isNaN(r)||t<=Is&&r<=Is||sd(i))&&(o.prevent||Pr(s,"tap",{x:i.clientX,y:i.clientY,sourceEvent:i,preventer:e}))}function zs(o){let i=[];for(;o;){if(o.nodeType===Node.DOCUMENT_NODE){i.push(o);break}if(o.nodeType===Node.DOCUMENT_FRAGMENT_NODE){i.push(o),o=o.host;continue}if(o.assignedSlot){o=o.assignedSlot;continue}o=o.parentNode}return i}function Mr(o,i){return i?i.closest?.(o)||Mr(o,i.getRootNode().host):null}function $r(o){return new Set(o?o.split(" ").filter(Boolean):[])}function Os(o){return o?[...o].join(" "):""}function T(o,i,e){e?o.setAttribute(i,e):o.removeAttribute(i)}function Rs(o){return $r(Array.isArray(o)?o.join(" "):o)}function zr(o,i,e){e=Rs(e);let t=$r(o.getAttribute(i));e.forEach(r=>t.add(r)),T(o,i,Os(t))}function Or(o,i,e){e=Rs(e);let t=$r(o.getAttribute(i));e.forEach(r=>t.delete(r)),T(o,i,Os(t))}function Qe(o){return o.nodeType===Node.TEXT_NODE&&o.textContent.trim()===""}function Ls(o){return o?!!(o.nodeType===Node.ELEMENT_NODE&&(customElements.get(o.localName)||o.children.length>0)||o.textContent?.trim()):!1}var ud=o=>class extends o{static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}_disabledChanged(e){this._setAriaDisabled(e)}_setAriaDisabled(e){T(this,"aria-disabled",e)}click(){this.disabled||super.click()}},oe=$(ud);var pd=o=>class extends o{ready(){super.ready(),this.addEventListener("keydown",e=>{this._onKeyDown(e)}),this.addEventListener("keyup",e=>{this._onKeyUp(e)})}_onKeyDown(e){switch(e.key){case"Enter":this._onEnter(e);break;case"Escape":this._onEscape(e);break;default:break}}_onKeyUp(e){}_onEnter(e){}_onEscape(e){}},se=$(pd);var Je=o=>class extends oe(se(o)){get _activeKeys(){return[" "]}ready(){super.ready(),Ne(this,"down",e=>{this._shouldSetActive(e)&&this._setActive(!0)}),Ne(this,"up",()=>{this._setActive(!1)})}disconnectedCallback(){super.disconnectedCallback(),this._setActive(!1)}_shouldSetActive(e){return!this.disabled}_onKeyDown(e){super._onKeyDown(e),this._shouldSetActive(e)&&this._activeKeys.includes(e.key)&&(this._setActive(!0),document.addEventListener("keyup",t=>{this._activeKeys.includes(t.key)&&this._setActive(!1)},{once:!0}))}_setActive(e){this.toggleAttribute("active",e)}};var fd=o=>class extends o{get _keyboardActive(){return K()}ready(){this.addEventListener("focusin",e=>{this._shouldSetFocus(e)&&this._setFocused(!0)}),this.addEventListener("focusout",e=>{this._shouldRemoveFocus(e)&&this._setFocused(!1)}),super.ready()}disconnectedCallback(){super.disconnectedCallback(),this.hasAttribute("focused")&&this._setFocused(!1)}focus(e){super.focus(e),e?.focusVisible!==!1&&this.setAttribute("focus-ring","")}_setFocused(e){this.toggleAttribute("focused",e),this.toggleAttribute("focus-ring",e&&this._keyboardActive)}_shouldSetFocus(e){return!0}_shouldRemoveFocus(e){return!0}},Q=$(fd);var et=o=>class extends oe(o){static get properties(){return{tabindex:{type:Number,reflectToAttribute:!0,observer:"_tabindexChanged",sync:!0},_lastTabIndex:{type:Number}}}_disabledChanged(e,t){super._disabledChanged(e,t),!this.__shouldAllowFocusWhenDisabled()&&(e?(this.tabindex!==void 0&&(this._lastTabIndex=this.tabindex),this.setAttribute("tabindex","-1")):t&&(this._lastTabIndex!==void 0?this.setAttribute("tabindex",this._lastTabIndex):this.tabindex=void 0))}_tabindexChanged(e){this.__shouldAllowFocusWhenDisabled()||this.disabled&&e!==-1&&(this._lastTabIndex=e,this.setAttribute("tabindex","-1"))}focus(e){(!this.disabled||this.__shouldAllowFocusWhenDisabled())&&super.focus(e)}__shouldAllowFocusWhenDisabled(){return!1}};var md=["mousedown","mouseup","click","dblclick","keypress","keydown","keyup"],tt=o=>class extends Je(et(Q(o))){constructor(){super(),this.__onInteractionEvent=this.__onInteractionEvent.bind(this),md.forEach(e=>{this.addEventListener(e,this.__onInteractionEvent,!0)}),this.tabindex=0}get _activeKeys(){return["Enter"," "]}ready(){super.ready(),this.hasAttribute("role")||this.setAttribute("role","button"),this.__shouldAllowFocusWhenDisabled()&&this.style.setProperty("--_vaadin-button-disabled-pointer-events","auto")}_onKeyDown(e){super._onKeyDown(e),!(e.altKey||e.shiftKey||e.ctrlKey||e.metaKey)&&this._activeKeys.includes(e.key)&&(e.preventDefault(),this.click())}__onInteractionEvent(e){this.__shouldSuppressInteractionEvent(e)&&e.stopImmediatePropagation()}__shouldSuppressInteractionEvent(e){return this.disabled}};var Y=class{constructor(i,e,t={}){this.target=i,this.callback=e,this.forceInitial=t.forceInitial,this._storedNodes=[],this._isSlot=i instanceof HTMLSlotElement,this._connected=!1,this._scheduled=!1,this._boundSchedule=()=>{this._schedule()},this.connect(),t.syncInitial?this.flush():this._schedule()}connect(){this.target.addEventListener("slotchange",this._boundSchedule),this._connected=!0}disconnect(){this.target.removeEventListener("slotchange",this._boundSchedule),this._connected=!1}_schedule(){this._scheduled||(this._scheduled=!0,queueMicrotask(()=>{this._scheduled&&this.flush()}))}flush(){this._connected&&(this._scheduled=!1,this._processNodes())}_collectNodes(){let i=this._isSlot?[this.target]:[...this.target.querySelectorAll("slot")];return[...new Set(i.flatMap(e=>e.assignedNodes({flatten:!0})))]}_groupNodesBySlot(i){let e=new Map;return i.forEach(t=>{let r=t.assignedSlot;e.set(r,e.get(r)??[]),e.get(r).push(t)}),e}_collectMovedNodes(i){let e=this._groupNodesBySlot(i),t=this._groupNodesBySlot(this._storedNodes),r=[];return e.forEach((s,n)=>{let a=t.get(n)||[];new Set(a).difference(new Set(s)).size>0||a.forEach((l,d)=>{s.indexOf(l)!==d&&r.push(l)})}),r}_processNodes(){let i=this._collectNodes(),e=i.filter(s=>!this._storedNodes.includes(s)),t=this._storedNodes.filter(s=>!i.includes(s)),r=this._collectMovedNodes(i);(e.length||t.length||r.length||this.forceInitial)&&this.callback({addedNodes:e,currentNodes:i,movedNodes:r,removedNodes:t}),this.forceInitial&&(this.forceInitial=!1),this._storedNodes=i}};var _d=0;function W(){return _d++}var O=class extends EventTarget{static generateId(i,e="default"){return`${e}-${i.localName}-${W()}`}constructor(i,e,t,r={}){super();let{initializer:s,multiple:n,observe:a,useUniqueId:l,uniqueIdPrefix:d}=r;this.host=i,this.slotName=e,this.tagName=t,this.observe=typeof a=="boolean"?a:!0,this.multiple=typeof n=="boolean"?n:!1,this.slotInitializer=s,n&&(this.nodes=[]),l&&(this.defaultId=this.constructor.generateId(i,d||e))}hostConnected(){this.initialized||(this.multiple?this.initMultiple():this.initSingle(),this.observe&&this.observeSlot(),this.initialized=!0)}initSingle(){let i=this.getSlotChild();i?(this.node=i,this.initAddedNode(i)):(i=this.attachDefaultNode(),this.initNode(i))}initMultiple(){let i=this.getSlotChildren();if(i.length===0){let e=this.attachDefaultNode();e&&(this.nodes=[e],this.initNode(e))}else this.nodes=i,i.forEach(e=>{this.initAddedNode(e)})}attachDefaultNode(){let{host:i,slotName:e,tagName:t}=this,r=this.defaultNode;return!r&&t&&(r=document.createElement(t),r instanceof Element&&(e!==""&&r.setAttribute("slot",e),this.defaultNode=r)),r&&(this.node=r,i.appendChild(r)),r}getSlotChildren(){let{slotName:i}=this;return Array.from(this.host.childNodes).filter(e=>e.nodeType===Node.ELEMENT_NODE&&e.hasAttribute("data-slot-ignore")?!1:e.nodeType===Node.ELEMENT_NODE&&e.slot===i||e.nodeType===Node.TEXT_NODE&&e.textContent.trim()&&i==="")}getSlotChild(){return this.getSlotChildren()[0]}initNode(i){let{slotInitializer:e}=this;e&&e(i,this.host)}initCustomNode(i){}teardownNode(i){}initAddedNode(i){i!==this.defaultNode&&(this.initCustomNode(i),this.initNode(i))}observeSlot(){let{slotName:i}=this,e=i===""?"slot:not([name])":`slot[name=${i}]`,t=this.host.shadowRoot.querySelector(e);new Y(t,({addedNodes:r,removedNodes:s})=>{let n=this.multiple?this.nodes:[this.node],a=r.filter(l=>!Qe(l)&&!n.includes(l)&&!(l.nodeType===Node.ELEMENT_NODE&&l.hasAttribute("data-slot-ignore")));s.length&&(this.multiple?this.nodes=n.filter(l=>!s.includes(l)):s.includes(this.node)&&(this.node=null),s.forEach(l=>{this.teardownNode(l)})),a?.length>0&&(this.multiple?(this.defaultNode&&this.defaultNode.remove(),this.nodes=[...n,...a].filter(l=>l!==this.defaultNode),a.forEach(l=>{this.initAddedNode(l)})):(this.node&&this.node.remove(),this.node=a[0],this.initAddedNode(this.node)))})}};var M=class extends O{constructor(i){super(i,"tooltip"),this.setTarget(i)}initCustomNode(i){i.target=this.target,this.ariaTarget!==void 0&&(i.ariaTarget=this.ariaTarget),this.context!==void 0&&(i.context=this.context),this.manual!==void 0&&(i.manual=this.manual),this.position!==void 0&&(i._position=this.position),this.shouldShow!==void 0&&(i.shouldShow=this.shouldShow),this.manual||this.host.setAttribute("has-tooltip",""),this.#t(i),i.addEventListener("content-changed",this.#e)}teardownNode(i){this.manual||this.host.removeAttribute("has-tooltip"),i.removeEventListener("content-changed",this.#e),this.#t(null)}setAriaTarget(i){this.ariaTarget=i;let e=this.node;e&&(e.ariaTarget=i)}setContext(i){this.context=i;let e=this.node;e&&(e.context=i)}setManual(i){this.manual=i;let e=this.node;e&&(e.manual=i)}setPosition(i){this.position=i;let e=this.node;e&&(e._position=i)}setShouldShow(i){this.shouldShow=i;let e=this.node;e&&(e.shouldShow=i)}setTarget(i){this.target=i;let e=this.node;e&&(e.target=i)}open(i){let e=this.node;e?.isConnected&&e._stateController.open(i)}close(i){let e=this.node;e&&e._stateController.close(i)}#e=i=>{this.#t(i.target)};#t(i){this.dispatchEvent(new CustomEvent("tooltip-changed",{detail:{node:i}}))}};var Ds=u`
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
`;var Rr=class extends tt(N(w(g(y(m))))){static get is(){return"vaadin-drawer-toggle"}static get styles(){return[ui,Ds]}static get properties(){return{ariaLabel:{type:String,value:"Toggle navigation panel",reflectToAttribute:!0,sync:!0},_showFallbackIcon:{type:Boolean,value:!1}}}constructor(){super(),this.addEventListener("click",()=>{this.dispatchEvent(new CustomEvent("drawer-toggle-click",{bubbles:!0,composed:!0}))})}render(){return p`
      <slot id="slot" @slotchange="${this._toggleFallbackIcon}">
        <div part="icon"></div>
      </slot>
      <div part="icon" ?hidden="${!this._showFallbackIcon}"></div>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this._toggleFallbackIcon(),this._tooltipController=new M(this),this.addController(this._tooltipController)}_toggleFallbackIcon(){let i=this.$.slot.assignedNodes();this._showFallbackIcon=i.length>0&&i.every(e=>Qe(e))}};_(Rr);var q={ATTRIBUTE:1,CHILD:2,PROPERTY:3,BOOLEAN_ATTRIBUTE:4,EVENT:5,ELEMENT:6},P=o=>(...i)=>({_$litDirective$:o,values:i}),L=class{constructor(i){}get _$AU(){return this._$AM._$AU}_$AT(i,e,t){this._$Ct=i,this._$AM=e,this._$Ci=t}_$AS(i,e){return this.update(i,e)}update(i,e){return this.render(...e)}};var J=P(class extends L{constructor(o){if(super(o),o.type!==q.ATTRIBUTE||o.name!=="class"||o.strings?.length>2)throw Error("`classMap()` can only be used in the `class` attribute and must be the only part in the attribute.")}render(o){return" "+Object.keys(o).filter(i=>o[i]).join(" ")+" "}update(o,[i]){if(this.st===void 0){this.st=new Set,o.strings!==void 0&&(this.nt=new Set(o.strings.join(" ").split(/\s/).filter(t=>t!=="")));for(let t in i)i[t]&&!this.nt?.has(t)&&this.st.add(t);return this.render(i)}let e=o.element.classList;for(let t of this.st)t in i||(e.remove(t),this.st.delete(t));for(let t in i){let r=!!i[t];r===this.st.has(t)||this.nt?.has(t)||(r?(e.add(t),this.st.add(t)):(e.remove(t),this.st.delete(t)))}return z}});var it=u`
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
`;var Fs=u`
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
`;var Lr=class extends E(w(g(y(m)))){static get is(){return"vaadin-badge"}static get styles(){return[Fs,it]}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{number:{type:Number}}}render(){let i=(this._theme||"").split(" "),e=i.includes("icon-only"),t=i.includes("number-only"),r=i.includes("dot");return p`
      <div part="icon" class="${J({"sr-only":t||r})}">
        <slot name="icon"></slot>
      </div>
      <div part="number" class="${J({"sr-only":e||r})}">${this.number}</div>
      <div part="content" class="${J({"sr-only":t||e||r})}">
        <slot></slot>
      </div>
    `}willUpdate(i){super.willUpdate(i),i.has("number")&&this.toggleAttribute("has-number",this.number!=null)}firstUpdated(){super.firstUpdated(),this.__contentSlot=this.shadowRoot.querySelector("slot:not([name])"),this.__slotObserver=new Y(this.__contentSlot,()=>{this.__updateHasContent()},{syncInitial:!0});let i=this.shadowRoot.querySelector('slot[name="icon"]');this.__iconSlotObserver=new Y(i,({currentNodes:e})=>{this.toggleAttribute("has-icon",e.length>0)},{syncInitial:!0}),this.__textObserver=new MutationObserver(()=>{this.__updateHasContent()}),this.__textObserver.observe(this,{characterData:!0,subtree:!0})}__updateHasContent(){let i=this.__contentSlot.assignedNodes({flatten:!0});this.toggleAttribute("has-content",i.some(e=>!Qe(e)))}};_(Lr);var Dr=class extends tt(E(w(g(y(m))))){static get is(){return"vaadin-button"}static get styles(){return ui}static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}render(){return p`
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
    `}ready(){super.ready(),this._tooltipController=new M(this),this.addController(this._tooltipController)}__shouldAllowFocusWhenDisabled(){return window.Vaadin.featureFlags.accessibleDisabledButtons}};_(Dr);var Bs=(o="vaadin-details-summary")=>u`
  :host {
    align-items: center;
    background: var(--${v(o)}-background, transparent);
    background-origin: border-box;
    border: var(--${v(o)}-border-width, 0) solid
      var(--${v(o)}-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--${v(o)}-border-radius, var(--vaadin-radius-m));
    box-sizing: border-box;
    color: var(--${v(o)}-text-color, var(--vaadin-text-color));
    cursor: var(--vaadin-clickable-cursor);
    display: flex;
    font-size: var(--${v(o)}-font-size, inherit);
    font-weight: var(--${v(o)}-font-weight, 500);
    gap: var(--${v(o)}-gap, 0 var(--vaadin-gap-s));
    height: var(--${v(o)}-height, auto);
    outline: calc(var(--vaadin-focus-ring-width) * var(--_focus-ring, 0)) solid var(--vaadin-focus-ring-color);
    outline-offset: 1px;
    padding: var(
      --${v(o)}-padding,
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
`;var Fr=class extends tt(N(w(g(y(m))))){static get is(){return"vaadin-details-summary"}static get styles(){return Bs()}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{opened:{type:Boolean,reflectToAttribute:!0}}}render(){return p`
      <span part="toggle" aria-hidden="true"></span>
      <div part="content" role="presentation"><slot></slot></div>
    `}};_(Fr);var gd=o=>class extends Q(et(o)){static get properties(){return{autofocus:{type:Boolean},focusElement:{type:Object,readOnly:!0,observer:"_focusElementChanged",sync:!0},_lastTabIndex:{value:0}}}constructor(){super(),this._boundOnBlur=this._onBlur.bind(this),this._boundOnFocus=this._onFocus.bind(this)}ready(){super.ready(),this.autofocus&&!this.disabled&&requestAnimationFrame(()=>{this.focus()})}focus(e){if(this.focusElement&&!this.disabled){if(this.focusElement.focus({preventScroll:!!e?.preventScroll}),!Z(this.focusElement))return;e?.focusVisible!==!1&&this.setAttribute("focus-ring","")}}blur(){this.focusElement&&this.focusElement.blur()}click(){this.focusElement&&!this.disabled&&this.focusElement.click()}_focusElementChanged(e,t){e?(e.disabled=this.disabled,this._addFocusListeners(e),this.__forwardTabIndex(this.tabindex)):t&&this._removeFocusListeners(t)}_addFocusListeners(e){e.addEventListener("blur",this._boundOnBlur),e.addEventListener("focus",this._boundOnFocus)}_removeFocusListeners(e){e.removeEventListener("blur",this._boundOnBlur),e.removeEventListener("focus",this._boundOnFocus)}_onFocus(e){e.stopPropagation(),this.dispatchEvent(new Event("focus"))}_onBlur(e){e.stopPropagation(),this.dispatchEvent(new Event("blur"))}_shouldSetFocus(e){return e.target===this.focusElement}_shouldRemoveFocus(e){return e.target===this.focusElement}_disabledChanged(e,t){super._disabledChanged(e,t),this.focusElement&&(this.focusElement.disabled=e),e&&this.blur()}_tabindexChanged(e){this.__forwardTabIndex(e)}__forwardTabIndex(e){e!==void 0&&this.focusElement&&(this.focusElement.tabIndex=e,e!==-1&&(this.tabindex=void 0)),this.disabled&&e&&(e!==-1&&(this._lastTabIndex=e),this.tabindex=void 0),e===void 0&&this.hasAttribute("tabindex")&&this.removeAttribute("tabindex")}},rt=$(gd);var vd=o=>class extends o{static get properties(){return{stateTarget:{type:Object,observer:"_stateTargetChanged"}}}static get delegateAttrs(){return[]}static get delegateProps(){return[]}ready(){super.ready(),this._createDelegateAttrsObserver(),this._createDelegatePropsObserver()}_stateTargetChanged(e){e&&(this._ensureAttrsDelegated(),this._ensurePropsDelegated())}_createDelegateAttrsObserver(){this._createMethodObserver(`_delegateAttrsChanged(${this.constructor.delegateAttrs.join(", ")})`)}_createDelegatePropsObserver(){this._createMethodObserver(`_delegatePropsChanged(${this.constructor.delegateProps.join(", ")})`)}_ensureAttrsDelegated(){this.constructor.delegateAttrs.forEach(e=>{this._delegateAttribute(e,this[e])})}_ensurePropsDelegated(){this.constructor.delegateProps.forEach(e=>{this._delegateProperty(e,this[e])})}_delegateAttrsChanged(...e){this.constructor.delegateAttrs.forEach((t,r)=>{this._delegateAttribute(t,e[r])})}_delegatePropsChanged(...e){this.constructor.delegateProps.forEach((t,r)=>{this._delegateProperty(t,e[r])})}_delegateAttribute(e,t){this.stateTarget&&(e==="invalid"&&this._delegateAttribute("aria-invalid",t?"true":!1),typeof t=="boolean"?this.stateTarget.toggleAttribute(e,t):T(this.stateTarget,e,t))}_delegateProperty(e,t){this.stateTarget&&(this.stateTarget[e]=t)}},Ce=$(vd);var ee=class extends O{#e;constructor(i,e,t,r={}){super(i,e,t,{...r,useUniqueId:!0})}initCustomNode(i){this.#t(i),this._notifyChange(i)}teardownNode(i){let e=this.getSlotChild();e&&e!==this.defaultNode?this._notifyChange(e):(this.restoreDefaultNode(),this.updateDefaultNode(this.node))}attachDefaultNode(){let i=super.attachDefaultNode();return i&&this.#t(i),i}restoreDefaultNode(){}updateDefaultNode(i){this._notifyChange(i)}observeNode(i){this.#e&&this.#e.disconnect(),this.#e=new MutationObserver(e=>{e.forEach(t=>{let r=t.target,s=r===this.node;t.type==="attributes"?s&&this.#t(r):(s||r.parentElement===this.node)&&this._notifyChange(this.node)})}),this.#e.observe(i,{attributes:!0,attributeFilter:["id"],childList:!0,subtree:!0,characterData:!0})}_notifyChange(i){this.dispatchEvent(new CustomEvent("slot-content-changed",{detail:{hasContent:Ls(i),node:i}}))}#t(i){let e=!this.nodes||i===this.nodes[0];i.nodeType===Node.ELEMENT_NODE&&(!this.multiple||e)&&!i.id&&(i.id=this.defaultId)}};var mi=class extends ee{static generateId(i){return super.generateId(i,"content")}constructor(i){super(i,"",null,{multiple:!0})}};var Ns=o=>class extends o{static get properties(){return{opened:{type:Boolean,value:!1,reflectToAttribute:!0,notify:!0},_contentElements:{type:Array}}}static get observers(){return["_openedOrContentChanged(opened, _contentElements)"]}constructor(){super(),this._contentController=new mi(this),this._contentController.addEventListener("slot-content-changed",e=>{let t=e.target.nodes||[];this._contentElements=t.filter(r=>r.parentNode===this)})}ready(){super.ready(),this.addController(this._contentController),this.addEventListener("click",({target:e})=>{if(this.disabled||e.localName==="a")return;let t=this.focusElement;t&&(e===t||t.contains(e))&&(this.opened=!this.opened)})}_openedOrContentChanged(e,t){t&&t.forEach(r=>{r.setAttribute("aria-hidden",e?"false":"true")})}};var _i=class extends ee{constructor(i,e){super(i,"summary",e)}initSingle(){super.initSingle(),this.node&&this.node===this.defaultNode&&this._notifyChange(this.node)}setSummary(i){this.summary=i,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{summary:i}=this;i&&i.trim()!==""&&this.attachDefaultNode()}updateDefaultNode(i){i&&(i.textContent=this.summary),super.updateDefaultNode(i)}};var Hs=o=>class extends Ns(rt(Ce(o))){static get properties(){return{summary:{type:String,observer:"_summaryChanged"}}}static get observers(){return["__updateAriaControls(focusElement, _contentElements)","__updateAriaExpanded(focusElement, opened)"]}static get delegateProps(){return["disabled","opened","_theme"]}constructor(){super(),this._summaryController=new _i(this,"vaadin-details-summary"),this._summaryController.addEventListener("slot-content-changed",e=>{let{node:t}=e.target;this._setFocusElement(t),this.stateTarget=t,this._tooltipController.setTarget(t)}),this._tooltipController=new M(this),this._tooltipController.setPosition("bottom-start")}ready(){super.ready(),this.addController(this._summaryController),this.addController(this._tooltipController)}_delegateProperty(e,t){if(this.stateTarget){if(e==="_theme"){this._delegateAttribute("theme",t);return}super._delegateProperty(e,t)}}_setAriaDisabled(){}_summaryChanged(e){this._summaryController.setSummary(e)}__updateAriaControls(e,t){if(e&&t){let r=t[0];T(e,"aria-controls",r?.id)}}__updateAriaExpanded(e,t){e&&e.setAttribute("aria-expanded",t?"true":"false")}};var Br=class extends Hs(E(w(g(y(m))))){static get is(){return"vaadin-details"}static get styles(){return u`
      :host {
        display: block;
      }

      :host([hidden]),
      :host(:not([opened])) [part='content'] {
        display: none !important;
      }
    `}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return p`
      <slot name="summary"></slot>

      <div part="content">
        <slot></slot>
      </div>

      <slot name="tooltip"></slot>
    `}};_(Br);function st(o){return Mr("vaadin-grid-cell-content",o)?.assignedSlot?.closest(".cell")}function nt(o){return o.__cells||Array.from(o.querySelectorAll(".body-cell"))}function ne(o,i){[...o.children].forEach(i)}function gi(o,i){nt(o).forEach(i);let e=o.querySelector(".details-cell");e&&i(e)}function Vs(o,i,e){let t=1;o.forEach(r=>{t%10===0&&(t+=1),r._order=e+t*i,t+=1})}function Hr(o,i,e){switch(typeof e){case"boolean":o.toggleAttribute(i,e);break;case"string":o.setAttribute(i,e);break;default:o.removeAttribute(i);break}}function _e(o,i,e){o.classList.toggle(i,e||e===""),o.part.toggle(i,e||e===""),o.part.length===0&&o.removeAttribute("part")}function Nr(o,i,e){o.forEach(t=>{_e(t,i,e)})}function Tt(o,i){let e=nt(o);Object.entries(i).forEach(([t,r])=>{Hr(o,t,r);let s=`${t}-row`;_e(o,s,r),Nr(e,`${s}-cell`,r)})}function Vr(o,i){let e=nt(o);Object.entries(i).forEach(([t,r])=>{let s=o.getAttribute(t);if(Hr(o,t,r),s){let n=`${t}-${s}-row`;_e(o,n,!1),Nr(e,`${n}-cell`,!1)}if(r){let n=`${t}-${r}-row`;_e(o,n,r),Nr(e,`${n}-cell`,r)}})}function at(o,i,e,t,r){Hr(o,i,e),r&&_e(o,r,!1),_e(o,t||`${i}-cell`,e)}function js(o){return nt(o).find(i=>i._content.querySelector("vaadin-grid-tree-toggle"))}var ot=class o{constructor(i,e){this.__host=i,this.__callback=e,this.__currentSlots=[],this.__onMutation=this.__onMutation.bind(this),this.__observer=new MutationObserver(this.__onMutation),this.__observer.observe(i,{childList:!0}),this.__initialCallDebouncer=S.debounce(this.__initialCallDebouncer,R,()=>this.__onMutation())}disconnect(){this.__observer.disconnect(),this.__initialCallDebouncer.cancel(),this.__toggleSlotChangeListeners(!1)}flush(){this.__onMutation()}__toggleSlotChangeListeners(i){this.__currentSlots.forEach(e=>{i?e.addEventListener("slotchange",this.__onMutation):e.removeEventListener("slotchange",this.__onMutation)})}__onMutation(){let i=!this.__currentColumns;this.__currentColumns||=[];let e=o.getColumns(this.__host),t=e.filter(a=>!this.__currentColumns.includes(a)),r=this.__currentColumns.filter(a=>!e.includes(a)),s=this.__currentColumns.some((a,l)=>a!==e[l]);this.__currentColumns=e,this.__toggleSlotChangeListeners(!1),this.__currentSlots=[...this.__host.children].filter(a=>a instanceof HTMLSlotElement),this.__toggleSlotChangeListeners(!0),(i||t.length||r.length||s)&&this.__callback(t,r)}static __isColumnElement(i){return i.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(i.localName)}static getColumns(i){let e=[],t=i._isColumnElement||o.__isColumnElement;return[...i.children].forEach(r=>{t(r)?e.push(r):r instanceof HTMLSlotElement&&[...r.assignedElements({flatten:!0})].filter(s=>t(s)).forEach(s=>e.push(s))}),e}};var Us=o=>class extends o{#e;static get properties(){return{resizable:{type:Boolean,sync:!0,value(){if(this.localName==="vaadin-grid-column-group")return;let e=this.parentNode;return e?.localName==="vaadin-grid-column-group"&&e.resizable||!1}},frozen:{type:Boolean,value:!1,sync:!0},frozenToEnd:{type:Boolean,value:!1,sync:!0},rowHeader:{type:Boolean,value:!1,sync:!0},hidden:{type:Boolean,value:!1,sync:!0},header:{type:String,sync:!0},textAlign:{type:String,sync:!0},headerPartName:{type:String,sync:!0},footerPartName:{type:String,sync:!0},_lastFrozen:{type:Boolean,value:!1,sync:!0},_bodyContentHidden:{type:Boolean,value:!1},_firstFrozenToEnd:{type:Boolean,value:!1,sync:!0},_order:{type:Number,sync:!0},_reorderStatus:{type:Boolean,sync:!0},_emptyCells:Array,_headerCell:{type:Object,sync:!0},_footerCell:{type:Object,sync:!0},_grid:Object,__initialized:{type:Boolean,value:!0},headerRenderer:{type:Function,sync:!0},_headerRenderer:{type:Function,computed:"_computeHeaderRenderer(headerRenderer, header, __initialized)"},footerRenderer:{type:Function,sync:!0},_footerRenderer:{type:Function,computed:"_computeFooterRenderer(footerRenderer, __initialized)"}}}static get observers(){return["_widthChanged(width, _cells)","_frozenChanged(frozen, _headerCell, _footerCell, _cells)","_frozenToEndChanged(frozenToEnd, _headerCell, _footerCell, _cells)","_flexGrowChanged(flexGrow, _cells)","_textAlignChanged(textAlign)","_lastFrozenChanged(_lastFrozen)","_firstFrozenToEndChanged(_firstFrozenToEnd)","_onRendererOrBindingChanged(_renderer, _cells, _bodyContentHidden, path)","_onHeaderRendererOrBindingChanged(_headerRenderer, _headerCell, path, header)","_onFooterRendererOrBindingChanged(_footerRenderer, _footerCell)","_resizableChanged(resizable)","_reorderStatusChanged(_reorderStatus, _headerCell, _footerCell, _cells)","_hiddenChanged(hidden, _headerCell, _footerCell, _cells)","_rowHeaderChanged(rowHeader, _cells)","__headerFooterPartNameChanged(headerPartName, footerPartName)"]}get _grid(){return this.#e??=this._findHostGrid(),this.#e}get _allCells(){return[].concat(this._cells||[]).concat(this._emptyCells||[]).concat(this._headerCell).concat(this._footerCell).filter(e=>e)}constructor(){super(),this._id=W()}disconnectedCallback(){super.disconnectedCallback(),this.#e=void 0}_findHostGrid(){let e=this;for(;e&&!/^vaadin.*grid(-pro)?$/u.test(e.localName);)e=e.assignedSlot?e.assignedSlot.parentNode:e.parentNode;return e||void 0}_renderHeaderAndFooter(){this._renderHeaderCellContent(this._headerRenderer,this._headerCell),this._renderFooterCellContent(this._footerRenderer,this._footerCell)}_flexGrowChanged(e){this.parentElement?._columnPropChanged?.("flexGrow"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(t=>{t.style.flexGrow=e})}_widthChanged(e){this.parentElement?._columnPropChanged?.("width"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(t=>{t.style.width=e})}_frozenChanged(e){this.parentElement?._columnPropChanged?.("frozen",e),this._allCells.forEach(t=>{at(t,"frozen",e)}),this._grid?._frozenCellsChanged?.()}_frozenToEndChanged(e){this.parentElement?._columnPropChanged?.("frozenToEnd",e),this._allCells.forEach(t=>{this._grid&&t.parentElement===this._grid.$.sizer||at(t,"frozen-to-end",e)}),this._grid?._frozenCellsChanged?.()}_lastFrozenChanged(e){this._allCells.forEach(t=>{at(t,"last-frozen",e)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._lastFrozen=e)}_firstFrozenToEndChanged(e){this._allCells.forEach(t=>{this._grid&&t.parentElement===this._grid.$.sizer||at(t,"first-frozen-to-end",e)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._firstFrozenToEnd=e)}_rowHeaderChanged(e,t){t?.forEach(r=>{r.setAttribute("role",e?"rowheader":"gridcell")})}_generateHeader(e){return e.substr(e.lastIndexOf(".")+1).replace(/([A-Z])/gu,"-$1").toLowerCase().replace(/-/gu," ").replace(/^./u,t=>t.toUpperCase())}_reorderStatusChanged(e){let t=this.__previousReorderStatus,r=t?`reorder-${t}-cell`:"",s=`reorder-${e}-cell`;this._allCells.forEach(n=>{at(n,"reorder-status",e,s,r)}),this.__previousReorderStatus=e}_resizableChanged(e){e!==void 0&&this._grid?.__scheduleRenderHeaderFooter?.()}_textAlignChanged(e){e!==void 0&&(this._grid?.__scheduleRenderHeaderFooter?.(),this._grid?.__scheduleRenderBody?.())}_hiddenChanged(e){this.parentElement?._columnPropChanged?.("hidden",e),!!e!=!!this._previousHidden&&this._grid&&(this._grid._debouncerHiddenChanged=S.debounce(this._grid._debouncerHiddenChanged,G,()=>{this._grid?._renderColumnTree?.()}),this._grid._debounceUpdateFrozenColumn?.(),this._grid._resetKeyboardNavigation?.()),this._previousHidden=e}_runRenderer(e,t,r){let s=r?.item&&!t.parentElement.hidden;if(!(s||e===this._headerRenderer||e===this._footerRenderer))return;let a=[t._content,this];s&&a.push(r),e.apply(this,a)}__renderCellsContent(e,t){this.hidden||!this._grid||t.forEach(r=>{if(!r.parentElement)return;let s=this._grid.__getRowModel(r.parentElement);e&&(r._renderer!==e&&this._clearCellContent(r),r._renderer=e,this._runRenderer(e,r,s))})}_clearCellContent(e){e._content.innerHTML="",delete e._content._$litPart$}_renderHeaderCellContent(e,t){!t||!e||(this.__renderCellsContent(e,[t]),this._grid?.__scheduleRenderHeaderFooter?.(),this._grid?.__scheduleRenderBody?.())}_onHeaderRendererOrBindingChanged(e,t,...r){this._renderHeaderCellContent(e,t)}__headerFooterPartNameChanged(){this._grid?.__scheduleRenderHeaderFooter?.()}_renderBodyCellsContent(e,t){!t||!e||this.__renderCellsContent(e,t)}_onRendererOrBindingChanged(e,t,...r){this._renderBodyCellsContent(e,t)}_renderFooterCellContent(e,t){!t||!e||(this.__renderCellsContent(e,[t]),this._grid?.__scheduleRenderHeaderFooter?.())}_onFooterRendererOrBindingChanged(e,t){this._renderFooterCellContent(e,t)}__setTextContent(e,t){e.textContent!==t&&(e.textContent=t)}__textHeaderRenderer(){this.__setTextContent(this._headerCell._content,this.header)}_defaultHeaderRenderer(){this.path&&this.__setTextContent(this._headerCell._content,this._generateHeader(this.path))}_defaultRenderer(e,t,{item:r}){this.path&&this.__setTextContent(e,X(this.path,r))}_defaultFooterRenderer(){}_computeHeaderRenderer(e,t){return e||(t!=null?this.__textHeaderRenderer:this._defaultHeaderRenderer)}_computeRenderer(e){return e||this._defaultRenderer}_computeFooterRenderer(e){return e||this._defaultFooterRenderer}},Ws=o=>class extends Us(N(o)){static get properties(){return{width:{type:String,value:"100px",sync:!0},flexGrow:{type:Number,value:1,sync:!0},renderer:{type:Function,sync:!0},_renderer:{type:Function,computed:"_computeRenderer(renderer, __initialized)"},path:{type:String,sync:!0},autoWidth:{type:Boolean,value:!1},_focusButtonMode:{type:Boolean,value:!1},_cells:{type:Array}}}_widthChanged(i){if(i==null){this.width=this.constructor.elementProperties.get("width").value;return}super._widthChanged(i)}};var jr=class extends Ws(g(m)){static get is(){return"vaadin-grid-column"}};_(jr);var k=o=>o??x;var qs=u`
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

  :host([theme~='column-borders']) {
    --_column-border-width: var(--vaadin-grid-column-border-width, 1px);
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
`;var Gs=navigator.userAgent.match(/iP(?:hone|ad;(?: U;)? CPU) OS (\d+)/u),bd=Gs&&Gs[1]>=8,Ks=3,Ys={_ratio:.5,_scrollerPaddingTop:0,_scrollPosition:0,_physicalSize:0,_physicalAverage:0,_physicalAverageCount:0,_physicalTop:0,_virtualCount:0,_estScrollHeight:0,_scrollHeight:0,_viewportHeight:0,_viewportWidth:0,_physicalItems:null,_physicalSizes:null,_firstVisibleIndexVal:null,_lastVisibleIndexVal:null,_maxPages:2,_templateCost:0,get _physicalBottom(){return this._physicalTop+this._physicalSize},get _scrollBottom(){return this._scrollPosition+this._viewportHeight},get _virtualEnd(){return this._virtualStart+this._physicalCount-1},get _hiddenContentSize(){return this._physicalSize-this._viewportHeight},get _maxScrollTop(){return this._estScrollHeight-this._viewportHeight+this._scrollOffset},get _maxVirtualStart(){let o=this._virtualCount;return Math.max(0,o-this._physicalCount)},get _virtualStart(){return this._virtualStartVal||0},set _virtualStart(o){o=this._clamp(o,0,this._maxVirtualStart),this._virtualStartVal=o},get _physicalStart(){return this._physicalStartVal||0},set _physicalStart(o){o%=this._physicalCount,o<0&&(o=this._physicalCount+o),this._physicalStartVal=o},get _physicalEnd(){return(this._physicalStart+this._physicalCount-1)%this._physicalCount},get _physicalCount(){return this._physicalCountVal||0},set _physicalCount(o){this._physicalCountVal=o},get _optPhysicalSize(){return this._viewportHeight===0?1/0:this._viewportHeight*this._maxPages},get _isVisible(){return!!(this.offsetWidth||this.offsetHeight)},get firstVisibleIndex(){let o=this._firstVisibleIndexVal;if(o==null){let i=this._physicalTop+this._scrollOffset;o=this._iterateItems((e,t)=>{if(i+=this._getPhysicalSizeIncrement(e),i>this._scrollPosition)return t})||0,this._firstVisibleIndexVal=o}return o},get lastVisibleIndex(){let o=this._lastVisibleIndexVal;if(o==null){let i=this._physicalTop+this._scrollOffset;this._iterateItems((e,t)=>{i<this._scrollBottom&&(o=t),i+=this._getPhysicalSizeIncrement(e)}),this._lastVisibleIndexVal=o}return o},get _scrollOffset(){return this._scrollerPaddingTop+this.scrollOffset},_scrollHandler(){let o=Math.max(0,Math.min(this._maxScrollTop,this._scrollTop)),i=o-this._scrollPosition,e=i>=0;if(this._scrollPosition=o,this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,Math.abs(i)>this._physicalSize&&this._physicalSize>0){i-=this._scrollOffset;let t=Math.round(i/this._physicalAverage);this._virtualStart+=t,this._physicalStart+=t,this._physicalTop=Math.min(Math.floor(this._virtualStart)*this._physicalAverage,this._scrollPosition),this._update()}else if(this._physicalCount>0){let t=this._getReusables(e);e?(this._physicalTop=t.physicalTop,this._virtualStart+=t.indexes.length,this._physicalStart+=t.indexes.length):(this._virtualStart-=t.indexes.length,this._physicalStart-=t.indexes.length),this._update(t.indexes,e?null:t.indexes),this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,0),R)}},_getReusables(o){let i,e,t,r=[],s=this._hiddenContentSize*this._ratio,n=this._virtualStart,a=this._virtualEnd,l=this._physicalCount,d=this._physicalTop+this._scrollOffset,c=this._physicalBottom+this._scrollOffset,h=this._scrollPosition,f=this._scrollBottom;for(o?(i=this._physicalStart,e=h-d):(i=this._physicalEnd,e=c-f);t=this._getPhysicalSizeIncrement(i),e-=t,!(r.length>=l||e<=s);)if(o){if(a+r.length+1>=this._virtualCount||d+t>=h-this._scrollOffset)break;r.push(i),d+=t,i=(i+1)%l}else{if(n-r.length<=0||d+this._physicalSize-t<=f)break;r.push(i),d-=t,i=i===0?l-1:i-1}return{indexes:r,physicalTop:d-this._scrollOffset}},_update(o,i){if(!(o&&o.length===0||this._physicalCount===0)){if(this._assignModels(o),this._updateMetrics(o),i)for(;i.length;){let e=i.pop();this._physicalTop-=this._getPhysicalSizeIncrement(e)}this._positionItems(),this._updateScrollerSize()}},_isClientFull(){return this._scrollBottom!==0&&this._physicalBottom-1>=this._scrollBottom&&this._physicalTop<=this._scrollPosition},_increasePoolIfNeeded(o){let e=this._clamp(this._physicalCount+o,Ks,this._virtualCount-this._virtualStart)-this._physicalCount,t=Math.round(this._physicalCount*.5);if(!(e<0)){if(e>0){let r=window.performance.now();[].push.apply(this._physicalItems,this._createPool(e));for(let s=0;s<e;s++)this._physicalSizes.push(0);this._physicalCount+=e,this._physicalStart>this._physicalEnd&&this._isIndexRendered(this._focusedVirtualIndex)&&this._getPhysicalIndex(this._focusedVirtualIndex)<this._physicalEnd&&(this._physicalStart+=e),this._update(),this._templateCost=(window.performance.now()-r)/e,t=Math.round(this._physicalCount*.5)}this._virtualEnd>=this._virtualCount-1||t===0||(this._isClientFull()?this._physicalSize<this._optPhysicalSize&&this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,this._clamp(Math.round(50/this._templateCost),1,t)),ii):this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,t),R))}},_render(){if(!(!this.isAttached||!this._isVisible))if(this._physicalCount!==0){let o=this._getReusables(!0);this._physicalTop=o.physicalTop,this._virtualStart+=o.indexes.length,this._physicalStart+=o.indexes.length,this._update(o.indexes),this._update(),this._increasePoolIfNeeded(0)}else this._virtualCount>0&&(this.updateViewportBoundaries(),this._increasePoolIfNeeded(Ks))},_itemsChanged(o){o.path==="items"&&(this._virtualStart=0,this._physicalTop=0,this._virtualCount=this.items?this.items.length:0,this._physicalIndexForKey={},this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._physicalItems||(this._physicalItems=[]),this._physicalSizes||(this._physicalSizes=[]),this._physicalStart=0,this._scrollTop>this._scrollOffset&&this._resetScrollPosition(0),this._debounce("_render",this._render,G))},_iterateItems(o,i){let e,t,r,s;if(arguments.length===2&&i){for(s=0;s<i.length;s++)if(e=i[s],t=this._computeVidx(e),(r=o.call(this,e,t))!=null)return r}else{for(e=this._physicalStart,t=this._virtualStart;e<this._physicalCount;e++,t++)if((r=o.call(this,e,t))!=null)return r;for(e=0;e<this._physicalStart;e++,t++)if((r=o.call(this,e,t))!=null)return r}},_computeVidx(o){return o>=this._physicalStart?this._virtualStart+(o-this._physicalStart):this._virtualStart+(this._physicalCount-this._physicalStart)+o},_positionItems(){this._adjustScrollPosition();let o=this._physicalTop;this._iterateItems(i=>{this.translate3d(0,`${o}px`,0,this._physicalItems[i]),o+=this._physicalSizes[i]})},_getPhysicalSizeIncrement(o){return this._physicalSizes[o]},_adjustScrollPosition(){let o=this._virtualStart===0?this._physicalTop:Math.min(this._scrollPosition+this._physicalTop,0);if(o!==0){this._physicalTop-=o;let i=this._scrollPosition;!bd&&i>0&&this._resetScrollPosition(i-o)}},_resetScrollPosition(o){this.scrollTarget&&o>=0&&(this._scrollTop=o,this._scrollPosition=this._scrollTop)},_updateScrollerSize(o){let i=this._physicalBottom+Math.max(this._virtualCount-this._physicalCount-this._virtualStart,0)*this._physicalAverage;this._estScrollHeight=i,(o||this._scrollHeight===0||this._scrollPosition>=i-this._physicalSize||Math.abs(i-this._scrollHeight)>=this._viewportHeight)&&(this.$.items.style.height=`${i}px`,this._scrollHeight=i)},scrollToIndex(o){if(typeof o!="number"||o<0||o>this.items.length-1||(De(),this._physicalCount===0))return;o=this._clamp(o,0,this._virtualCount-1),(!this._isIndexRendered(o)||o>=this._maxVirtualStart)&&(this._virtualStart=o-1),this._assignModels(),this._updateMetrics(),this._physicalTop=this._virtualStart*this._physicalAverage;let i=this._physicalStart,e=this._virtualStart,t=0,r=this._hiddenContentSize;for(;e<o&&t<=r;)t+=this._getPhysicalSizeIncrement(i),i=(i+1)%this._physicalCount,e+=1;this._updateScrollerSize(!0),this._positionItems(),this._resetScrollPosition(this._physicalTop+this._scrollOffset+t),this._increasePoolIfNeeded(0),this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null},_resetAverage(){this._physicalAverage=0,this._physicalAverageCount=0},_resizeHandler(){this._debounce("_render",()=>{this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._isVisible?(this.updateViewportBoundaries(),this.toggleScrollListener(!0),this._resetAverage(),this._render()):this.toggleScrollListener(!1)},G)},_isIndexRendered(o){return o>=this._virtualStart&&o<=this._virtualEnd},_getPhysicalIndex(o){return(this._physicalStart+(o-this._virtualStart))%this._physicalCount},_clamp(o,i,e){return Math.min(e,Math.max(i,o))},_debounce(o,i,e){this._debouncers||(this._debouncers={}),this._debouncers[o]=S.debounce(this._debouncers[o],e,i.bind(this)),ri(this._debouncers[o])}};var yd=1e5,Ur=1e3,Pt=class{constructor({createElements:i,updateElement:e,scrollTarget:t,scrollContainer:r,reorderElements:s,elementsContainer:n,__disableHeightPlaceholder:a}){this.isAttached=!0,this._vidxOffset=0,this.createElements=i,this.updateElement=e,this.scrollTarget=t,this.scrollContainer=r,this.reorderElements=s,this.elementsContainer=n||r,this.__disableHeightPlaceholder=a??!1,this._maxPages=1.3,this.__placeholderHeight=200,this.__elementHeightQueue=Array(10),this.timeouts={SCROLL_REORDER:500,PREVENT_OVERSCROLL:500,FIX_INVALID_ITEM_POSITIONING:100},this.__resizeObserver=new ResizeObserver(()=>this._resizeHandler()),getComputedStyle(this.scrollTarget).overflow==="visible"&&(this.scrollTarget.style.overflow="auto"),getComputedStyle(this.scrollContainer).position==="static"&&(this.scrollContainer.style.position="relative"),this.__resizeObserver.observe(this.scrollTarget),this.scrollTarget.addEventListener("scroll",()=>this._scrollHandler()),new ResizeObserver(([{contentRect:d}])=>{let c=d.width===0&&d.height===0;!c&&this.__scrollTargetHidden&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition),this.__scrollTargetHidden=c}).observe(this.scrollTarget),this.elementsContainer.addEventListener("focusin",()=>this.__onElementFocused()),this.reorderElements&&(this.scrollTarget.addEventListener("mousedown",d=>{d.target===this.scrollTarget&&(this.__mouseDown=!0)}),this.scrollTarget.addEventListener("mouseup",()=>{this.__mouseDown=!1,this.__pendingReorder&&this.__reorderElements()}))}get scrollOffset(){return 0}get adjustedFirstVisibleIndex(){return this.firstVisibleIndex+this._vidxOffset}get adjustedLastVisibleIndex(){return this.lastVisibleIndex+this._vidxOffset}get _maxVirtualIndexOffset(){return this.size-this._virtualCount}__hasPlaceholders(){return this.__getVisibleElements().some(i=>i.__virtualizerPlaceholder)}scrollToIndex(i){if(typeof i!="number"||isNaN(i)||this.size===0||!this.scrollTarget.offsetHeight)return;delete this.__pendingScrollToIndex,this._physicalCount<=3&&this.flush(),i=this._clamp(i,0,this.size-1);let e=this.__getVisibleElements().length,t=Math.floor(i/this.size*this._virtualCount);this._virtualCount-t<e?(t=this._virtualCount-(this.size-i),this._vidxOffset=this._maxVirtualIndexOffset):t<e?i<Ur?(t=i,this._vidxOffset=0):(t=Ur,this._vidxOffset=i-t):this._vidxOffset=i-t,this.__skipNextVirtualIndexAdjust=!0,super.scrollToIndex(t),this.adjustedFirstVisibleIndex!==i&&this._scrollTop<this._maxScrollTop&&(this._scrollTop-=this.__getIndexScrollOffset(i)||0),this._scrollHandler(),this.__hasPlaceholders()&&(this.__pendingScrollToIndex=i)}flush(){this.scrollTarget.offsetHeight!==0&&(this._resizeHandler(),De(),this._scrollHandler(),this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.flush(),this.__scrollReorderDebouncer&&this.__scrollReorderDebouncer.flush())}hostConnected(){this.scrollTarget.offsetParent&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition)}update(i=0,e=this.size-1){let t=[];this.__getVisibleElements().forEach(r=>{r.__virtualIndex>=i&&r.__virtualIndex<=e&&(this.__updateElement(r,r.__virtualIndex,!0),t.push(r))}),this.__afterElementsUpdated(t)}_updateMetrics(i){De();let e=0,t=0,r=this._physicalAverageCount,s=this._physicalAverage;this._iterateItems((n,a)=>{t+=this._physicalSizes[n];let l=this._physicalSizes[n];this._physicalSizes[n]=Math.ceil(this.__getBorderBoxHeight(this._physicalItems[n])),this._physicalSizes[n]!==l&&(this.__resizeObserver.unobserve(this._physicalItems[n]),this.__resizeObserver.observe(this._physicalItems[n],{box:"border-box"})),e+=this._physicalSizes[n],this._physicalAverageCount+=this._physicalSizes[n]?1:0},i),this._physicalSize=this._physicalSize+e-t,this._physicalAverageCount!==r&&(this._physicalAverage=Math.round((s*r+e)/this._physicalAverageCount))}__getBorderBoxHeight(i){let e=getComputedStyle(i),t=parseFloat(e.height)||0;if(e.boxSizing==="border-box")return t;let r=parseFloat(e.paddingBottom)||0,s=parseFloat(e.paddingTop)||0,n=parseFloat(e.borderBottomWidth)||0,a=parseFloat(e.borderTopWidth)||0;return t+r+s+n+a}__updateElement(i,e,t){i.__virtualizerPlaceholder&&(i.style.paddingTop="",i.style.opacity="",i.__virtualizerPlaceholder=!1),!this.__preventElementUpdates&&(i.__lastUpdatedIndex!==e||t)&&(this.updateElement(i,e),i.__lastUpdatedIndex=e)}__afterElementsUpdated(i){this.__disableHeightPlaceholder||i.forEach(e=>{let t=e.offsetHeight;if(t===0)e.style.paddingTop=`${this.__placeholderHeight}px`,e.style.opacity="0",e.__virtualizerPlaceholder=!0,this.__placeholderClearDebouncer=S.debounce(this.__placeholderClearDebouncer,G,()=>this._resizeHandler());else{this.__elementHeightQueue.push(t),this.__elementHeightQueue.shift();let r=this.__elementHeightQueue.filter(s=>s!==void 0);this.__placeholderHeight=Math.round(r.reduce((s,n)=>s+n,0)/r.length)}}),this.__pendingScrollToIndex!==void 0&&!this.__hasPlaceholders()&&this.scrollToIndex(this.__pendingScrollToIndex)}__getIndexScrollOffset(i){let e=this.__getVisibleElements().find(t=>t.__virtualIndex===i);return e?this.scrollTarget.getBoundingClientRect().top-e.getBoundingClientRect().top:void 0}__restoreScrollOffset(i,e){let t=this.__getIndexScrollOffset(i);e!==void 0&&t!==void 0&&(this._scrollTop+=e-t)}get size(){return this.__size}set size(i){if(i===this.size)return;this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.cancel(),this._debouncers&&this._debouncers._increasePoolIfNeeded&&this._debouncers._increasePoolIfNeeded.cancel();let e=i>0&&this._scrollTop>0,t,r;e&&(t=this.adjustedFirstVisibleIndex,r=this.__getIndexScrollOffset(t)),this.__size=i,this.__preventElementUpdates=e,this._itemsChanged({path:"items"}),De(),e&&(t=Math.min(t,i-1),this.scrollToIndex(t),this.__restoreScrollOffset(t,r)),this.__preventElementUpdates=!1,this._isVisible||this._assignModels(),this.elementsContainer.children.length||requestAnimationFrame(()=>this._resizeHandler()),this._updateScrollerSize(!0),this._resizeHandler(),De(),this._debounce("_update",this._update,R)}get _scrollTop(){return this.scrollTarget.scrollTop}set _scrollTop(i){this.scrollTarget.scrollTop=i}get items(){return{length:Math.min(this.size,yd)}}get offsetHeight(){return this.scrollTarget.offsetHeight}get $(){return{items:this.scrollContainer}}updateViewportBoundaries(){this._scrollerPaddingTop=parseInt(window.getComputedStyle(this.scrollTarget)["padding-top"],10),this._viewportHeight=this.scrollTarget.offsetHeight}_createPool(i){let e=this.createElements(i),t=document.createDocumentFragment();return e.forEach(r=>{r.style.position="absolute",t.appendChild(r),this.__resizeObserver.observe(r,{box:"border-box"})}),this.elementsContainer.appendChild(t),e}_assignModels(i){let e=[];this._iterateItems((t,r)=>{let s=this._physicalItems[t];s.hidden=r>=this.size,s.hidden?delete s.__lastUpdatedIndex:(s.__virtualIndex=r+(this._vidxOffset||0),this.__updateElement(s,s.__virtualIndex),e.push(s))},i),this.__afterElementsUpdated(e)}_isClientFull(){return setTimeout(()=>{this.__clientFull=!0}),this.__clientFull||super._isClientFull()}translate3d(i,e,t,r){r.style.transform=`translateY(${e})`}toggleScrollListener(){}__getFocusedElement(){return this.__getVisibleElements().find(i=>i.matches(":focus-within"))}__nextFocusableSiblingMissing(i,e){return e.indexOf(i)===e.length-1&&this.size>i.__virtualIndex+1}__previousFocusableSiblingMissing(i,e){return e.indexOf(i)===0&&i.__virtualIndex>0}__onElementFocused(){if(!this.reorderElements)return;let i=this.__getFocusedElement();if(!i)return;let e=this.__getVisibleElements();(this.__previousFocusableSiblingMissing(i,e)||this.__nextFocusableSiblingMissing(i,e))&&this.flush();let t=this.__getVisibleElements();this.__nextFocusableSiblingMissing(i,t)?(this._scrollTop+=Math.ceil(i.getBoundingClientRect().bottom)-Math.floor(this.scrollTarget.getBoundingClientRect().bottom-1),this.flush()):this.__previousFocusableSiblingMissing(i,t)&&(this._scrollTop-=Math.ceil(this.scrollTarget.getBoundingClientRect().top+1)-Math.floor(i.getBoundingClientRect().top),this.flush())}_scrollHandler(){if(this.scrollTarget.offsetHeight===0)return;this._adjustVirtualIndexOffset(this._scrollTop-this._scrollPosition);let i=this._scrollTop-this._scrollPosition;if(super._scrollHandler(),this._physicalCount!==0){let e=i>=0,t=this._getReusables(!e);t.indexes.length&&(this._physicalTop=t.physicalTop,e?(this._virtualStart-=t.indexes.length,this._physicalStart-=t.indexes.length):(this._virtualStart+=t.indexes.length,this._physicalStart+=t.indexes.length),this._resizeHandler())}i&&(this.__fixInvalidItemPositioningDebouncer=S.debounce(this.__fixInvalidItemPositioningDebouncer,B.after(this.timeouts.FIX_INVALID_ITEM_POSITIONING),()=>this.__fixInvalidItemPositioning()),this.__overscrollDebouncer?.isActive()||(this.scrollTarget.style.overscrollBehavior="none"),this.__overscrollDebouncer=S.debounce(this.__overscrollDebouncer,B.after(this.timeouts.PREVENT_OVERSCROLL),()=>{this.scrollTarget.style.overscrollBehavior=null})),this.reorderElements&&(this.__scrollReorderDebouncer=S.debounce(this.__scrollReorderDebouncer,B.after(this.timeouts.SCROLL_REORDER),()=>this.__reorderElements())),this._scrollPosition===0&&this.firstVisibleIndex!==0&&Math.abs(i)>0&&this.scrollToIndex(0)}_resizeHandler(){super._resizeHandler();let i=this.adjustedLastVisibleIndex===this.size-1,e=this._physicalTop-this._scrollPosition;if(i&&e>0){let t=Math.ceil(e/this._physicalAverage);this._virtualStart=Math.max(0,this._virtualStart-t),this._physicalStart=Math.max(0,this._physicalStart-t),super.scrollToIndex(this._virtualCount-1),this.scrollTarget.scrollTop=this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight}}__fixInvalidItemPositioning(){if(!this.scrollTarget.isConnected)return;let i=this._physicalTop>this._scrollTop,e=this._physicalBottom<this._scrollBottom,t=this.adjustedFirstVisibleIndex===0,r=this.adjustedLastVisibleIndex===this.size-1;if(i&&!t||e&&!r){let s=e,n=this._ratio;this._ratio=0,this._scrollPosition=this._scrollTop+(s?-1:1),this._scrollHandler(),this._ratio=n}}_increasePoolIfNeeded(i){if(this._physicalCount>2&&this._physicalAverage>0&&i>0){let t=Math.ceil(this._optPhysicalSize/this._physicalAverage)-this._physicalCount;super._increasePoolIfNeeded(Math.max(i,Math.min(100,t)))}else super._increasePoolIfNeeded(i)}get _optPhysicalSize(){let i=super._optPhysicalSize;return i<=0||this.__hasPlaceholders()?i:i+this.__getItemHeightBuffer()}__getItemHeightBuffer(){if(this._physicalCount===0)return 0;let i=Math.ceil(this._viewportHeight*(this._maxPages-1)/2),e=Math.max(...this._physicalSizes);return e>Math.min(...this._physicalSizes)?Math.max(0,e-i):0}__getVisibleElements(){return Array.from(this.elementsContainer.children).filter(i=>!i.hidden)}__reorderElements(){if(this.__mouseDown){this.__pendingReorder=!0;return}this.__pendingReorder=!1;let i=this._virtualStart+(this._vidxOffset||0),e=this.__getVisibleElements(),t=this.__getFocusedElement()||e[0];if(!t)return;let r=t.__virtualIndex-i,s=e.indexOf(t)-r;if(s>0)for(let n=0;n<s;n++)this.elementsContainer.appendChild(e[n]);else if(s<0)for(let n=e.length+s;n<e.length;n++)this.elementsContainer.insertBefore(e[n],e[0]);if(be){let{transform:n}=this.scrollTarget.style;this.scrollTarget.style.transform="translateZ(0)",setTimeout(()=>{this.scrollTarget.style.transform=n})}}_adjustVirtualIndexOffset(i){let e=this._maxVirtualIndexOffset;if(this._virtualCount>=this.size)this._vidxOffset=0;else if(this.__skipNextVirtualIndexAdjust)this.__skipNextVirtualIndexAdjust=!1;else if(Math.abs(i)>1e4){let t=this._scrollTop/(this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight);this._vidxOffset=Math.round(t*e)}else{let t=this._vidxOffset,r=Ur,s=100,n,a,l=()=>{n=this.adjustedFirstVisibleIndex,a=this.__getIndexScrollOffset(n)};this._scrollTop===0?t!==0&&(l(),this._vidxOffset=0,super.scrollToIndex(0)):this.firstVisibleIndex<r&&this._vidxOffset>0&&(l(),this._vidxOffset-=Math.min(this._vidxOffset,s),super.scrollToIndex(this.firstVisibleIndex+(t-this._vidxOffset))),this._scrollTop>=this._maxScrollTop&&this._maxScrollTop>0?t!==e&&(l(),this._vidxOffset=e,super.scrollToIndex(this._virtualCount-1)):this.firstVisibleIndex>this._virtualCount-r&&this._vidxOffset<e&&(l(),this._vidxOffset+=Math.min(e-this._vidxOffset,s),super.scrollToIndex(this.firstVisibleIndex-(this._vidxOffset-t))),n!==void 0&&this.__restoreScrollOffset(n,a)}}};Object.setPrototypeOf(Pt.prototype,Ys);var lt=class{constructor(i){this.__adapter=new Pt(i)}get firstVisibleIndex(){return this.__adapter.adjustedFirstVisibleIndex}get lastVisibleIndex(){return this.__adapter.adjustedLastVisibleIndex}get size(){return this.__adapter.size}set size(i){this.__adapter.size=i}scrollToIndex(i){this.__adapter.scrollToIndex(i)}update(i=0,e=this.size-1){this.__adapter.update(i,e)}flush(){this.__adapter.flush()}hostConnected(){this.__adapter.hostConnected()}};var{I:xd}=es,Xs=o=>o;var Qs={HTML:1,SVG:2,MATHML:3},He=(o,i)=>i===void 0?o?._$litType$!==void 0:o?._$litType$===i,Js=o=>o?._$litType$?.h!=null;var en=o=>o.strings===void 0,Zs=()=>document.createComment(""),ge=(o,i,e)=>{let t=o._$AA.parentNode,r=i===void 0?o._$AB:i._$AA;if(e===void 0){let s=t.insertBefore(Zs(),r),n=t.insertBefore(Zs(),r);e=new xd(s,n,o,o.options)}else{let s=e._$AB.nextSibling,n=e._$AM,a=n!==o;if(a){let l;e._$AQ?.(o),e._$AM=o,e._$AP!==void 0&&(l=o._$AU)!==n._$AU&&e._$AP(l)}if(s!==r||a){let l=e._$AA;for(;l!==s;){let d=Xs(l).nextSibling;Xs(t).insertBefore(l,r),l=d}}}return e},Se=(o,i,e=o)=>(o._$AI(i,e),o),wd={},Mt=(o,i=wd)=>o._$AH=i,$t=o=>o._$AH,vi=o=>{o._$AR(),o._$AA.remove()},tn=o=>{o._$AR()};var rn=o=>Js(o)?o._$litType$.h:o.strings,Ee=P(class extends L{constructor(o){super(o),this.et=new WeakMap}render(o){return[o]}update(o,[i]){let e=He(this.it)?rn(this.it):null,t=He(i)?rn(i):null;if(e!==null&&(t===null||e!==t)){let r=$t(o).pop(),s=this.et.get(e);if(s===void 0){let n=document.createDocumentFragment();s=U(x,n),s.setConnected(!1),this.et.set(e,s)}Mt(s,[r]),ge(s,void 0,r)}if(t!==null){if(e===null||e!==t){let r=this.et.get(t);if(r!==void 0){let s=$t(r).pop();tn(o),ge(o,void 0,s),Mt(o,[s])}}this.it=i}else this.it=void 0;return this.render(i)}});var on=(o,i,e)=>{let t=new Map;for(let r=i;r<=e;r++)t.set(o[r],r);return t},Ie=P(class extends L{constructor(o){if(super(o),o.type!==q.CHILD)throw Error("repeat() can only be used in text expressions")}dt(o,i,e){let t;e===void 0?e=i:i!==void 0&&(t=i);let r=[],s=[],n=0;for(let a of o)r[n]=t?t(a,n):n,s[n]=e(a,n),n++;return{values:s,keys:r}}render(o,i,e){return this.dt(o,i,e).values}update(o,[i,e,t]){let r=$t(o),{values:s,keys:n}=this.dt(i,e,t);if(!Array.isArray(r))return this.ut=n,s;let a=this.ut??=[],l=[],d,c,h=0,f=r.length-1,b=0,C=s.length-1;for(;h<=f&&b<=C;)if(r[h]===null)h++;else if(r[f]===null)f--;else if(a[h]===n[b])l[b]=Se(r[h],s[b]),h++,b++;else if(a[f]===n[C])l[C]=Se(r[f],s[C]),f--,C--;else if(a[h]===n[C])l[C]=Se(r[h],s[C]),ge(o,l[C+1],r[h]),h++,C--;else if(a[f]===n[b])l[b]=Se(r[f],s[b]),ge(o,r[h],r[f]),f--,b++;else if(d===void 0&&(d=on(n,b,C),c=on(a,h,f)),d.has(a[h]))if(d.has(a[f])){let I=c.get(n[b]),V=I!==void 0?r[I]:null;if(V===null){let F=ge(o,r[h]);Se(F,s[b]),l[b]=F}else l[b]=Se(V,s[b]),ge(o,r[h],V),r[I]=null;b++}else vi(r[f]),f--;else vi(r[h]),h++;for(;b<=C;){let I=ge(o,l[C+1]);Se(I,s[b]),l[b++]=I}for(;h<=f;){let I=r[h++];I!==null&&vi(I)}return this.ut=n,Mt(o,l),z}});var sn="important",Cd=" !"+sn,zt=P(class extends L{constructor(o){if(super(o),o.type!==q.ATTRIBUTE||o.name!=="style"||o.strings?.length>2)throw Error("The `styleMap` directive must be used in the `style` attribute and must be the only part in the attribute.")}render(o){return Object.keys(o).reduce((i,e)=>{let t=o[e];return t==null?i:i+`${e=e.includes("-")?e:e.replace(/(?:^(webkit|moz|ms|o)|)(?=[A-Z])/g,"-$&").toLowerCase()}:${t};`},"")}update(o,[i]){let{style:e}=o.element;if(this.ft===void 0)return this.ft=new Set(Object.keys(i)),this.render(i);for(let t of this.ft)i[t]==null&&(this.ft.delete(t),t.includes("-")?e.removeProperty(t):e[t]=null);for(let t in i){let r=i[t];if(r!=null){this.ft.add(t);let s=typeof r=="string"&&r.endsWith(Cd);t.includes("-")||s?e.setProperty(t,s?r.slice(0,-11):r,s?sn:""):e[t]=r}}return z}});var Wr=class extends L{#e;#t;constructor(i){if(super(i),i.type!==q.ATTRIBUTE||i.name!=="part"||i.strings?.length>2)throw new Error("`partMap()` can only be used in the `part` attribute and must be the only binding in it.")}render(i){return` ${Object.keys(i).filter(e=>i[e]).join(" ")} `}update(i,[e]){if(this.#e===void 0)return this.#e=new Set,i.strings!==void 0&&(this.#t=new Set(i.strings.join(" ").split(/\s/u).filter(r=>r!==""))),Object.keys(e).forEach(r=>{e[r]&&!this.#t?.has(r)&&this.#e.add(r)}),this.render(e);let t=i.element.part;return this.#e.forEach(r=>{Object.hasOwn(e,r)||(t.remove(r),this.#e.delete(r))}),Object.keys(e).forEach(r=>{let s=!!e[r];s!==this.#e.has(r)&&!this.#t?.has(r)&&(s?(t.add(r),this.#e.add(r)):(t.remove(r),this.#e.delete(r)))}),z}},ve=P(Wr);function dt(o){return Object.fromEntries((o||"").split(/\s+/u).filter(i=>i!=="").map(i=>[i,!0]))}var Ot=(o,i)=>{let e=o._$AN;if(e===void 0)return!1;for(let t of e)t._$AO?.(i,!1),Ot(t,i);return!0},bi=o=>{let i,e;do{if((i=o._$AM)===void 0)break;e=i._$AN,e.delete(o),o=i}while(e?.size===0)},nn=o=>{for(let i;i=o._$AM;o=i){let e=i._$AN;if(e===void 0)i._$AN=e=new Set;else if(e.has(o))break;e.add(o),Id(i)}};function Sd(o){this._$AN!==void 0?(bi(this),this._$AM=o,nn(this)):this._$AM=o}function Ed(o,i=!1,e=0){let t=this._$AH,r=this._$AN;if(r!==void 0&&r.size!==0)if(i)if(Array.isArray(t))for(let s=e;s<t.length;s++)Ot(t[s],!1),bi(t[s]);else t!=null&&(Ot(t,!1),bi(t));else Ot(this,o)}var Id=o=>{o.type==q.CHILD&&(o._$AP??=Ed,o._$AQ??=Sd)},te=class extends L{constructor(){super(...arguments),this._$AN=void 0}_$AT(i,e,t){super._$AT(i,e,t),nn(this),this.isConnected=i._$AU}_$AO(i,e=!0){i!==this.isConnected&&(this.isConnected=i,i?this.reconnected?.():this.disconnected?.()),e&&(Ot(this,i),bi(this))}setValue(i){if(en(this._$Ct))this._$Ct._$AI(i,this);else{let e=[...this._$Ct._$AH];e[this._$Ci]=i,this._$Ct._$AI(e,this,0)}}disconnected(){}reconnected(){}};var qr=new WeakMap,an=P(class extends te{render(o){return x}update(o,[i]){let e=i!==this.G;return e&&this.rt(void 0),(e||this.lt!==this.ct)&&(this.G=i,this.ht=o.options?.host,this.rt(this.ct=o.element)),x}rt(o){if(this.G!==void 0)if(this.isConnected||(o=void 0),typeof this.G=="function"){let i=this.ht??globalThis,e=qr.get(i);e===void 0&&(e=new WeakMap,qr.set(i,e)),e.get(this.G)!==void 0&&this.G.call(this.ht,void 0),e.set(this.G,o),o!==void 0&&this.G.call(this.ht,o)}else this.G.value=o}get lt(){return typeof this.G=="function"?qr.get(this.ht??globalThis)?.get(this.G):this.G?.value}disconnected(){this.lt===this.ct&&this.rt(void 0)}reconnected(){this.rt(this.ct)}});var Gr=class extends te{#e;#t;#i=i=>{i&&(this.#e._focusButton=i,this.#e.focus=e=>i.focus(e))};update(i,[e,t,{textAlign:r,focusButton:s}={}]){let n=[e,t,r,s];if(this.#t?.every((l,d)=>l===n[d])&&this.#e._content.parentNode===e)return z;this.#t=n,this.#e=i.parentNode,this.#e._content??=document.createElement("vaadin-grid-cell-content"),this.#e._content.slot=t,this.#e._content.style.textAlign=r??"",e.contains(this.#e._content)||e.appendChild(this.#e._content);let a=p`<slot name="${t}"></slot>`;return s?p`<div role="button" tabindex="-1" ${an(this.#i)}>${a}</div>`:a}disconnected(){this.#e._content?.remove(),this.#t=void 0}},Ve=P(Gr);function Kr(o,i,e){return i===e.length-1||o.localName==="vaadin-grid-column-group"}function Yr(o,i,e){return o.some(t=>t.hidden||!Kr(t,i,e)?!1:t.headerRenderer?!0:t.header===null?!1:t.path||t.header!==void 0)}function Xr(o,i,e){return o.some(t=>t.hidden||!Kr(t,i,e)?!1:t.footerRenderer)}var ln=o=>class extends o{__scheduleRenderHeaderFooter(){this.__renderHeaderFooterDebouncer=S.debounce(this.__renderHeaderFooterDebouncer,R,()=>{this.__renderHeaderFooter()})}__renderHeaderFooter(){this.__renderHeaderFooterDebouncer?.cancel();let e=(this._columnTree??[]).map(t=>t.toSorted((r,s)=>r._order-s._order));e.flat().forEach(t=>{t._emptyCells=[]}),this.#e(e),this.#i(e),this._resetKeyboardNavigation(),this.__a11yUpdateGridSize(this._flatSize,this._columnTree,this.__emptyState)}#e(e){let t=this.#s(e,"header");U(t.map(this.#t),this.$.header,{host:this}),this.$.table.toggleAttribute("has-header",!!this.$.header.querySelector("tr:not([hidden])")),this.$.header.querySelectorAll(".header-cell").forEach(r=>{let s=r._column;r.parentElement===this.$.header.lastElementChild||s.localName==="vaadin-grid-column-group"?s._headerCell=r:s._emptyCells.push(r)})}#t=({level:e,cells:t,isLastRow:r,isFirstRow:s,isRowVisible:n})=>{let a={"first-header-row":s,"last-header-row":r};return p`
        <tr
          role="row"
          part="row header-row${ve(a)}"
          class="row header-row${J(a)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${Ie(t,({column:l})=>l._id,({column:l,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(l.hidden)return Ee(x);let f={"first-header-row-cell":s,"last-header-row-cell":r,"first-column-cell":d,"last-column-cell":c},b=h?dt(l.headerPartName):{};return Ee(p`
                <th
                  role="columnheader"
                  part="cell header-cell${ve({...f,...b})}"
                  class="cell header-cell${J(f)}"
                  style="${zt({width:l.width,"flex-grow":l.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${k(l._colSpan)}"
                  aria-colspan="${k(l._colSpan)}"
                  tabindex="-1"
                  ._column=${l}
                >
                  ${Ve(this,`vaadin-grid-header-cell-content-${e}-${l._id}`,{textAlign:l.textAlign})}
                  ${l.resizable?p`<div part="resize-handle" class="resize-handle"></div>`:x}
                </th>
              `)})}
        </tr>
      `};#i(e){let t=this.#s(e,"footer");U(t.map(this.#r),this.$.footer,{host:this}),this.$.table.toggleAttribute("has-footer",!!this.$.footer.querySelector("tr:not([hidden])")),this.$.footer.querySelectorAll(".footer-cell").forEach(r=>{let s=r._column;r.parentElement===this.$.footer.firstElementChild||s.localName==="vaadin-grid-column-group"?s._footerCell=r:s._emptyCells.push(r)})}#r=({level:e,cells:t,isLastRow:r,isFirstRow:s,isRowVisible:n})=>{let a={"first-footer-row":s,"last-footer-row":r};return p`
        <tr
          role="row"
          part="row footer-row${ve(a)}"
          class="row footer-row${J(a)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${Ie(t,({column:l})=>l._id,({column:l,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(l.hidden)return Ee(x);let f={"first-footer-row-cell":s,"last-footer-row-cell":r,"first-column-cell":d,"last-column-cell":c},b=h?dt(l.footerPartName):{};return Ee(p`
                <td
                  role="gridcell"
                  part="cell footer-cell${ve({...f,...b})}"
                  class="cell footer-cell${J(f)}"
                  style="${zt({width:l.width,"flex-grow":l.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${k(l._colSpan)}"
                  aria-colspan="${k(l._colSpan)}"
                  tabindex="-1"
                  ._column=${l}
                >
                  ${Ve(this,`vaadin-grid-footer-cell-content-${e}-${l._id}`,{textAlign:l.textAlign})}
                </td>
              `)})}
        </tr>
      `};#s(e,t){let r=e.map((n,a)=>{let l=n.filter(d=>!d.hidden);return{level:a,cells:n.map(d=>({column:d,isFirstCell:d===l.at(0),isLastCell:d===l.at(-1),isContentCell:Kr(d,a,e)})),isRowVisible:t==="header"?Yr(n,a,e):Xr(n,a,e)}});t==="footer"&&(r=r.toReversed());let s=r.filter(n=>n.isRowVisible);return r.map(n=>({...n,isFirstRow:n===s.at(0),isLastRow:n===s.at(-1)}))}};var dn=o=>class extends o{static get properties(){return{accessibleName:{type:String}}}static get observers(){return["__a11yUpdateGridSize(_flatSize, _columnTree, __emptyState)","__a11yI18nChanged(__effectiveI18n)"]}__a11yI18nChanged(){this.requestContentUpdate(),this.__a11yUpdateSorters()}__a11yGetHeaderRowCount(e){return e.filter(Yr).length}__a11yGetFooterRowCount(e){return e.filter(Xr).length}__a11yUpdateGridSize(e,t,r){if(e===void 0||t===void 0)return;let s=this.__a11yGetHeaderRowCount(t),n=this.__a11yGetFooterRowCount(t),l=(r?1:e)+s+n;this.$.table.setAttribute("aria-rowcount",l);let d=t.at(-1),c=r?1:l&&d?.length||0;this.$.table.setAttribute("aria-colcount",c),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows()}__a11yUpdateHeaderRows(){this.$.header.querySelectorAll("tr:not([hidden])").forEach((e,t)=>{e.setAttribute("aria-rowindex",t+1)})}__a11yUpdateFooterRows(){let e=this._flatSize||0;this.$.footer.querySelectorAll("tr:not([hidden])").forEach((t,r)=>{t.setAttribute("aria-rowindex",this.__a11yGetHeaderRowCount(this._columnTree)+e+r+1)})}__a11yUpdateRowSelected(e,t){e.setAttribute("aria-selected",!!t),gi(e,r=>{r.setAttribute("aria-selected",!!t)})}__a11yUpdateRowExpanded(e){let t=js(e);this.__isRowExpandable(e)?(e.setAttribute("aria-expanded","false"),t?.setAttribute("aria-expanded","false")):this.__isRowCollapsible(e)?(e.setAttribute("aria-expanded","true"),t?.setAttribute("aria-expanded","true")):(e.removeAttribute("aria-expanded"),t?.removeAttribute("aria-expanded"))}__a11yUpdateSorters(){Array.from(this.querySelectorAll("vaadin-grid-sorter")).forEach(e=>{e.__updateAccessibleName?.();let t=st(e);t&&t.setAttribute("aria-sort",{asc:"ascending",desc:"descending"}[String(e.direction)]||"none")})}};var Ad=o=>o.offsetParent&&!o.part.contains("body-cell")&&At(o)&&getComputedStyle(o).visibility!=="hidden",kd=(o,i)=>{let e=o.composedPath();return e.slice(0,e.indexOf(i)).some(t=>t.popover)},hn=o=>class extends o{static get properties(){return{activeItem:{type:Object,notify:!0,value:null,sync:!0}}}ready(){super.ready(),this.$.scroller.addEventListener("click",this._onClick.bind(this)),this.addEventListener("cell-activate",this._activateItem.bind(this)),this.addEventListener("row-activate",this._activateItem.bind(this))}_activateItem(e){let t=e.detail.model,r=t?t.item:null;r&&(this.activeItem=this._itemsEqual(this.activeItem,r)?null:r)}_shouldPreventCellActivationOnClick(e){let{cell:t}=this._getGridEventLocation(e);return e.defaultPrevented||e.skipCellActivate||!t||t.part.contains("details-cell")||t===this.$.emptystatecell||t._content.matches(":focus-within")||this._isFocusable(e.target)||e.target instanceof HTMLLabelElement||kd(e,t)}_onClick(e){if(this._shouldPreventCellActivationOnClick(e))return;let{cell:t}=this._getGridEventLocation(e);t&&this.dispatchEvent(new CustomEvent("cell-activate",{detail:{model:this.__getRowModel(t.parentElement)}}))}_isFocusable(e){return Ad(e)}};function ht(o,i){return o.split(".").reduce((e,t)=>e[t],i)}function cn(o,i,e){if(e.length===0)return!1;let t=!0;return o.forEach(({path:r})=>{if(!r||r.indexOf(".")===-1)return;let s=r.replace(/\.[^.]*$/u,"");ht(s,e[0])===void 0&&(console.warn(`Path "${r}" used for ${i} does not exist in all of the items, ${i} is disabled.`),t=!1)}),t}function yi(o){return[void 0,null].indexOf(o)>=0?"":isNaN(o)?o.toString():o}function un(o,i){return o=yi(o),i=yi(i),o<i?-1:o>i?1:0}function Td(o,i){return o.sort((e,t)=>i.map(r=>r.direction==="asc"?un(ht(r.path,e),ht(r.path,t)):r.direction==="desc"?un(ht(r.path,t),ht(r.path,e)):0).reduce((r,s)=>r!==0?r:s,0))}function Pd(o,i){return o.filter(e=>i.every(t=>{let r=yi(ht(t.path,e)),s=yi(t.value).toString().toLowerCase();return r.toString().toLowerCase().includes(s)}))}var pn=o=>(i,e)=>{let t=o?[...o]:[];i.filters&&cn(i.filters,"filtering",t)&&(t=Pd(t,i.filters)),Array.isArray(i.sortOrders)&&i.sortOrders.length&&cn(i.sortOrders,"sorting",t)&&(t=Td(t,i.sortOrders));let r=Math.min(t.length,i.pageSize),s=i.page*r,n=s+r,a=t.slice(s,n);e(a,t.length)};var fn=o=>class extends o{static get properties(){return{items:{type:Array,sync:!0}}}static get observers(){return["__dataProviderOrItemsChanged(dataProvider, items, isAttached, items.*)"]}__setArrayDataProvider(e){let t=pn(this.items,{});t.__items=e,this._arrayDataProvider=t,this.size=e.length,this.dataProvider=t}_onDataProviderPageReceived(){super._onDataProviderPageReceived(),this._arrayDataProvider&&(this.size=this._flatSize)}__dataProviderOrItemsChanged(e,t,r){r&&(this._arrayDataProvider?e!==this._arrayDataProvider?(this._arrayDataProvider=void 0,this.items=void 0):t?this._arrayDataProvider.__items===t?this.clearCache():this.__setArrayDataProvider(t):(this._arrayDataProvider=void 0,this.dataProvider=void 0,this.size=0,this.clearCache()):t&&this.__setArrayDataProvider(t))}};var Zr=class extends te{#e;#t;update(i,[e,t]){return this.#t||(this.#e=e,this.#t=i.element,this.#t._column=t,this.register(t,this.#t)),x}disconnected(){let i=this.#t._column;this.#e._columnTree.at(-1).includes(i)||this.unregister(i,this.#t)}register(i,e){i._cells=[...i._cells??[],e]}unregister(i,e){i._cells=i._cells.filter(t=>t!==e)}},mn=P(Zr);var Qr=class extends L{#e;update(i){return this.#e||(this.#e=i.element,this.#t()),x}#t(){this.#e.childNodes.forEach(i=>{i.nodeType===Node.TEXT_NODE&&(i.nodeValue="")})}},_n=P(Qr);var Jr=class extends te{#e;#t;update(i,[e]){return this.#t||(this.#e=e,this.#t=i.element,this.#e._detailsCellResizeObserver.observe(this.#t),this.#e._frozenCellsChanged()),x}disconnected(){this.#e._detailsCellResizeObserver.unobserve(this.#t),this.#e._frozenCellsChanged()}},gn=P(Jr);var eo=class extends te{#e;update(i,[e]){return this.#e||(this.#e=i.element,this.#e._column=e,e._cells=[...e._cells??[],this.#e],e._sizerCell=this.#e),x}disconnected(){let i=this.#e._column;i._cells=i._cells.filter(e=>e!==this.#e),i._sizerCell=null}},vn=P(eo);var bn=o=>class extends o{__createBodyRow(){let e=document.createDocumentFragment();U(this.#t(),e,{host:this});let t=e.firstElementChild;return t.__id=W(),t.__renderRoot=e,t}__scheduleRenderBody(){this.__renderBodyDebouncer=S.debounce(this.__renderBodyDebouncer,R,()=>{this.__renderBody()})}__renderBody(){this.__renderBodyDebouncer?.cancel(),[...this.$.items.children].forEach(e=>{this.__renderBodyRow(e)})}__renderBodyRow(e){let t=this.#e(e);U(this.#t(t),e.__renderRoot,{host:this});let r=[...e.children];r.forEach(s=>{s.__parentRow=e}),e.__cells=r.filter(s=>s.classList.contains("body-cell"))}__scheduleRenderSizer(){this.__renderSizerDebouncer=S.debounce(this.__renderSizerDebouncer,R,()=>{this.__renderSizer()})}__renderSizer(){this.__renderSizerDebouncer?.cancel(),U(this.#i(),this.$.sizer,{host:this})}#e(e){let t=this._columnTree.at(-1).toSorted((c,h)=>c._order-h._order),r=t.filter(c=>!c.hidden),{index:s}=e,n=this.__getRowModel(e),a=!!n.expanded,l=!!this.__isRowExpandable(e),d=n.level>0||a||l;return{rowId:e.__id,item:this.__getRowItem(e),model:n,ariaRowIndex:s===void 0?void 0:s+this.__a11yGetHeaderRowCount(this._columnTree)+1,ariaLevel:d?n.level+1:void 0,isFirstRow:s===0,isLastRow:s===this._flatSize-1,isOddRow:s%2===1,isEvenRow:s%2===0,isExpanded:a,isCollapsed:l,isSelected:!!n.selected,isNonselectable:this.__isItemSelectable(n.item)===!1,isDetailsOpened:!!n.detailsOpened,cells:t.map(c=>({column:c,isFirstCell:c===r.at(0),isLastCell:c===r.at(-1)}))}}#t=({rowId:e,item:t,model:r,ariaRowIndex:s,ariaLevel:n,isFirstRow:a,isLastRow:l,isOddRow:d,isEvenRow:c,isExpanded:h,isCollapsed:f,isSelected:b,isNonselectable:C,isDetailsOpened:I,cells:V}={})=>{let F={"first-row":a,"last-row":l,"odd-row":d,"even-row":c,"expanded-row":h,"collapsed-row":f,"selected-row":b,"nonselectable-row":C,"details-opened-row":I};return p`
        <tr
          role="row"
          tabindex="-1"
          part="row body-row${ve(F)}"
          class="row body-row${J(F)}"
          aria-rowindex="${k(s)}"
          aria-level="${k(n)}"
          ?first="${a}"
          ?last="${l}"
          ?odd="${d}"
          ?even="${c}"
          ?expanded="${h}"
          ?collapsed="${f}"
          ?selected="${b}"
          ?nonselectable="${C}"
          ?details-opened="${I}"
          ?loading="${!t}"
          ${_n()}
        >
          ${Ie(V??[],({column:A})=>A._id,({column:A,isFirstCell:j,isLastCell:gt})=>{if(A.hidden||A._bodyContentHidden)return Ee(x);let le={"first-column-cell":j,"last-column-cell":gt,"first-row-cell":a,"last-row-cell":l,"odd-row-cell":d,"even-row-cell":c,"expanded-row-cell":h,"collapsed-row-cell":f,"selected-row-cell":b,"nonselectable-row-cell":C,"details-opened-row-cell":I,"loading-row-cell":!t},vt=t?dt(this.cellPartNameGenerator?.(A,r)):{};return Ee(p`
                <td
                  role="${A.rowHeader?"rowheader":"gridcell"}"
                  part="cell body-cell${ve({...le,...vt})}"
                  class="cell body-cell${J(le)}"
                  ?first-column="${j}"
                  ?last-column="${gt}"
                  tabindex="${A._focusButtonMode?x:"-1"}"
                  aria-controls="${this.rowDetailsRenderer?`vaadin-grid-details-cell-${e}`:x}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown="${this.__onCellMouseDown}"
                  @mouseenter="${this.__onCellMouseEnter}"
                  @mouseleave="${this.__onCellMouseLeave}"
                  ${mn(this,A)}
                >
                  ${Ve(this,`vaadin-grid-body-cell-content-${e}-${A._id}`,{textAlign:A.textAlign,focusButton:A._focusButtonMode})}
                </td>
              `)})}
          ${this.rowDetailsRenderer?p`
                  <td
                    id="vaadin-grid-details-cell-${e}"
                    role="gridcell"
                    part="cell details-cell${ve(t?dt(this.cellPartNameGenerator?.(void 0,r)):{})}"
                    class="cell details-cell"
                    tabindex="-1"
                    frozen
                    ?hidden="${!I}"
                    ._renderer="${I?this.rowDetailsRenderer:z}"
                    @keydown="${this.__onCellKeyDown}"
                    @mousedown="${this.__onCellMouseDown}"
                    @mouseenter="${this.__onCellMouseEnter}"
                    @mouseleave="${this.__onCellMouseLeave}"
                    ${gn(this)}
                  >
                    ${Ve(this,`vaadin-grid-details-cell-content-${e}`)}
                  </td>
                `:x}
        </tr>
      `};#i=()=>Ie(this._getColumnsInOrder(),e=>e._id,e=>p`
          <td part="cell body-cell" class="cell body-cell" ${vn(e)}>
            ${Ve(this,`vaadin-grid-sizer-cell-content-${e._id}`)}
          </td>
        `)};var yn=o=>class extends o{static get properties(){return{__pendingRecalculateColumnWidths:{type:Boolean,value:!0}}}static get observers(){return["__dataProviderChangedAutoWidth(dataProvider)","__columnTreeChangedAutoWidth(_columnTree)","__flatSizeChangedAutoWidth(_flatSize)"]}updated(i){super.updated(i),i.has("__hostVisible")&&!i.get("__hostVisible")&&this.__tryToRecalculateColumnWidthsIfPending()}__dataProviderChangedAutoWidth(i){this.__hasHadRenderedRowsForColumnWidthCalculation||this.recalculateColumnWidths()}__columnTreeChangedAutoWidth(i){queueMicrotask(()=>this.recalculateColumnWidths())}__flatSizeChangedAutoWidth(i){requestAnimationFrame(()=>{i&&!this.__hasHadRenderedRowsForColumnWidthCalculation?this.recalculateColumnWidths():this.__tryToRecalculateColumnWidthsIfPending()})}_onDataProviderPageLoaded(){super._onDataProviderPageLoaded(),this.__tryToRecalculateColumnWidthsIfPending()}_updateFrozenColumn(){super._updateFrozenColumn(),this.__tryToRecalculateColumnWidthsIfPending()}__getIntrinsicWidth(i){return this.__intrinsicWidthCache.has(i)||this.__calculateAndCacheIntrinsicWidths([i]),this.__intrinsicWidthCache.get(i)}__getDistributedWidth(i,e){if(i==null||i===this)return 0;let t=Math.max(this.__getIntrinsicWidth(i),this.__getDistributedWidth(this.__getParentColumnGroup(i),i));if(!e)return t;let r=i,s=t,n=r._visibleChildColumns.map(c=>this.__getIntrinsicWidth(c)).reduce((c,h)=>c+h,0),a=Math.max(0,s-n),d=this.__getIntrinsicWidth(e)/n*a;return this.__getIntrinsicWidth(e)+d}_recalculateColumnWidths(){this.__virtualizer.flush(),this.__renderHeaderFooterDebouncer?.flush(),this.__hasHadRenderedRowsForColumnWidthCalculation||=this._getRenderedRows().length>0,this.__intrinsicWidthCache=new Map;let i=this._firstVisibleIndex,e=this._lastVisibleIndex;this.__viewportRowsCache=this._getRenderedRows().filter(s=>s.index>=i&&s.index<=e);let t=this.__getAutoWidthColumns(),r=new Set;for(let s of t){let n=this.__getParentColumnGroup(s);for(;n&&!r.has(n);)r.add(n),n=this.__getParentColumnGroup(n)}this.__calculateAndCacheIntrinsicWidths([...t,...r]),t.forEach(s=>{s.width=`${this.__getDistributedWidth(s)}px`}),this.__intrinsicWidthCache.clear()}__getParentColumnGroup(i){let e=(i.assignedSlot||i).parentElement;return e&&e!==this?e:null}__setVisibleCellContentAutoWidth(i,e){i._allCells.filter(t=>this.$.items.contains(t)?this.__viewportRowsCache.includes(t.parentElement):!0).forEach(t=>{t.__measuringAutoWidth=e,t.__measuringAutoWidth?(t.__originalWidth=t.style.width,t.style.width="auto",t.style.position="absolute"):(t.style.width=t.__originalWidth,delete t.__originalWidth,t.style.position="")}),this.$.scroller.toggleAttribute("measuring-auto-width",e)}__getAutoWidthCellsMaxWidth(i){return i._allCells.reduce((e,t)=>t.__measuringAutoWidth?Math.max(e,t.offsetWidth+1):e,0)}__calculateAndCacheIntrinsicWidths(i){i.forEach(e=>this.__setVisibleCellContentAutoWidth(e,!0)),i.forEach(e=>{let t=this.__getAutoWidthCellsMaxWidth(e);this.__intrinsicWidthCache.set(e,t)}),i.forEach(e=>this.__setVisibleCellContentAutoWidth(e,!1))}recalculateColumnWidths(){if(!this.__isReadyForColumnWidthCalculation()){this.__pendingRecalculateColumnWidths=!0;return}this._recalculateColumnWidths()}__tryToRecalculateColumnWidthsIfPending(){this.__pendingRecalculateColumnWidths&&(this.__pendingRecalculateColumnWidths=!1,this.recalculateColumnWidths())}__getAutoWidthColumns(){return this._getColumns().filter(i=>!i.hidden&&i.autoWidth)}__isReadyForColumnWidthCalculation(){if(!this._columnTree)return!1;let i=this.__getAutoWidthColumns().filter(n=>!customElements.get(n.localName));if(i.length)return Promise.all(i.map(n=>customElements.whenDefined(n.localName))).then(()=>{this.__tryToRecalculateColumnWidthsIfPending()}),!1;let e=[...this.$.items.children].some(n=>n.index===void 0),t=this._debouncerHiddenChanged?.isActive(),r=this.__debounceUpdateFrozenColumn?.isActive(),s=this.clientHeight>0;return!this._dataProviderController.isLoading()&&!e&&!fe(this)&&!t&&!r&&s}};var xn=o=>class extends o{static get properties(){return{columnReorderingAllowed:{type:Boolean,value:!1},_orderBaseScope:{type:Number,value:1e7}}}static get observers(){return["_updateOrders(_columnTree)"]}ready(){super.ready(),Ne(this,"track",this._onTrackEvent),this._reorderGhost=this.shadowRoot.querySelector(".reorder-ghost"),this.addEventListener("touchstart",this._onTouchStart.bind(this)),this.addEventListener("touchmove",this._onTouchMove.bind(this)),this.addEventListener("touchend",this._onTouchEnd.bind(this)),this.addEventListener("contextmenu",this._onContextMenu.bind(this))}_onContextMenu(e){this.hasAttribute("reordering")&&(e.preventDefault(),de||this._onTrackEnd())}_cancelReorderForMultiTouch(e){return e.touches.length>1?(clearTimeout(this._startTouchReorderTimeout),this._draggedColumn&&this._onTrackEnd(),!0):!1}_onTouchStart(e){this._cancelReorderForMultiTouch(e)||(this._startTouchReorderTimeout=setTimeout(()=>{this._onTrackStart({detail:{x:e.touches[0].clientX,y:e.touches[0].clientY}})},100))}_onTouchMove(e){this._cancelReorderForMultiTouch(e)||(this._draggedColumn&&e.preventDefault(),clearTimeout(this._startTouchReorderTimeout))}_onTouchEnd(){clearTimeout(this._startTouchReorderTimeout),this._onTrackEnd()}_onTrackEvent(e){if(e.detail.state==="start"){let t=e.composedPath(),r=t[t.indexOf(this.$.header)-2];if(!r||!r._content||r._content.matches(":focus-within")||this.$.scroller.hasAttribute("column-resizing"))return;this._touchDevice||this._onTrackStart(e)}else e.detail.state==="track"?this._onTrack(e):e.detail.state==="end"&&this._onTrackEnd(e)}_onTrackStart(e){if(!this.columnReorderingAllowed)return;let t=e.composedPath?.();if(t?.slice(0,Math.max(0,t.indexOf(this))).some(s=>s.draggable))return;let r=this._cellFromPoint(e.detail.x,e.detail.y);if(!(!r||!r.part.contains("header-cell"))){for(this.toggleAttribute("reordering",!0),this._draggedColumn=r._column;this._draggedColumn.parentElement.childElementCount===1;)this._draggedColumn=this._draggedColumn.parentElement;this._setSiblingsReorderStatus(this._draggedColumn,"allowed"),this._draggedColumn._reorderStatus="dragging",this._updateGhost(r),this._reorderGhost.style.visibility="visible",this._updateGhostPosition(e.detail.x,this._touchDevice?e.detail.y-50:e.detail.y),this._autoScroller()}}_onTrack(e){if(!this._draggedColumn)return;let t=this._cellFromPoint(e.detail.x,e.detail.y);if(!t)return;let r=this._getTargetColumn(t,this._draggedColumn);if(this._isSwapAllowed(this._draggedColumn,r)&&this._isSwappableByPosition(r,e.detail.x)){let s=this._columnTree.findIndex(c=>c.includes(r)),n=this._getColumnsInOrder(s),a=n.indexOf(this._draggedColumn),l=n.indexOf(r),d=a<l?1:-1;for(let c=a;c!==l;c+=d)this._swapColumnOrders(this._draggedColumn,n[c+d]);this.__renderBody(),this.__renderSizer(),this.__renderHeaderFooter()}this._updateGhostPosition(e.detail.x,this._touchDevice?e.detail.y-50:e.detail.y),this._lastDragClientX=e.detail.x}_onTrackEnd(){this._draggedColumn&&(this.toggleAttribute("reordering",!1),this._draggedColumn._reorderStatus="",this._setSiblingsReorderStatus(this._draggedColumn,""),this._draggedColumn=null,this._lastDragClientX=null,this._reorderGhost.style.visibility="hidden",this.dispatchEvent(new CustomEvent("column-reorder",{detail:{columns:this._getColumnsInOrder()}})))}_getColumnsInOrder(e=this._columnTree.length-1){return this._columnTree[e].filter(t=>!t.hidden).sort((t,r)=>t._order-r._order)}_cellFromPoint(e=0,t=0){this._draggedColumn||this.$.scroller.toggleAttribute("no-content-pointer-events",!0);let r=this.shadowRoot.elementFromPoint(e,t);return this.$.scroller.toggleAttribute("no-content-pointer-events",!1),this._getCellFromElement(r)}_getCellFromElement(e){if(e){if(e._column)return e;let{parentElement:t}=e;if(t?._focusButton===e)return t}return null}_updateGhostPosition(e,t){let r=this._reorderGhost.getBoundingClientRect(),s=e-r.width/2,n=t-r.height/2,a=parseInt(this._reorderGhost._left||0),l=parseInt(this._reorderGhost._top||0);this._reorderGhost._left=a-(r.left-s),this._reorderGhost._top=l-(r.top-n),this._reorderGhost.style.transform=`translate(${this._reorderGhost._left}px, ${this._reorderGhost._top}px)`}_updateGhost(e){let t=this._reorderGhost;t.textContent=e._content.innerText;let r=window.getComputedStyle(e);return["boxSizing","display","width","height","background","alignItems","padding","border","flex-direction","overflow"].forEach(s=>{t.style[s]=r[s]}),t}_updateOrders(e){e!==void 0&&(e[0].forEach(t=>{t._order=0}),Vs(e[0],this._orderBaseScope,0))}_resetColumnOrder(){this._columnTree===void 0||this._columnTree.every(t=>t.every((r,s)=>s===0||r._order>=t[s-1]._order))||(this._columnTree=this._getColumnTree())}_setSiblingsReorderStatus(e,t){ne(e.parentNode,r=>{/column/u.test(r.localName)&&this._isSwapAllowed(r,e)&&(r._reorderStatus=t)})}_autoScroller(){if(this._lastDragClientX){let e=this._lastDragClientX-this.getBoundingClientRect().right+50,t=this.getBoundingClientRect().left-this._lastDragClientX+50;e>0?this.$.table.scrollLeft+=e/10:t>0&&(this.$.table.scrollLeft-=t/10)}this._draggedColumn&&setTimeout(()=>this._autoScroller(),10)}_isSwapAllowed(e,t){if(e&&t){let r=e!==t,s=e.parentElement===t.parentElement,n=e.frozen&&t.frozen||e.frozenToEnd&&t.frozenToEnd||!e.frozen&&!e.frozenToEnd&&!t.frozen&&!t.frozenToEnd;return r&&s&&n}}_isSwappableByPosition(e,t){let r=Array.from(this.$.header.querySelectorAll("tr:not([hidden]) .header-cell")).find(a=>e.contains(a._column)),s=this.$.header.querySelector("tr:not([hidden]) [reorder-status=dragging]").getBoundingClientRect(),n=r.getBoundingClientRect();return n.left>s.left?t>n.right-s.width:t<n.left+s.width}_swapColumnOrders(e,t){[e._order,t._order]=[t._order,e._order],this.__scheduleRenderBody(),this.__scheduleRenderSizer(),this.__scheduleRenderHeaderFooter(),this._debounceUpdateFrozenColumn()}_getTargetColumn(e,t){if(e&&t){let r=e._column;for(;r.parentElement!==t.parentElement&&r!==this;)r=r.parentElement;return r.parentElement===t.parentElement?r:e._column}}};var wn=o=>class extends o{ready(){super.ready();let e=this.$.scroller;Ne(e,"track",this._onHeaderTrack.bind(this)),e.addEventListener("touchstart",t=>{t.touches.length>1&&e.removeAttribute("column-resizing")}),e.addEventListener("touchmove",t=>{if(t.touches.length>1){e.removeAttribute("column-resizing");return}e.hasAttribute("column-resizing")&&t.preventDefault()}),e.addEventListener("contextmenu",t=>t.target.part.contains("resize-handle")&&t.preventDefault()),e.addEventListener("mousedown",t=>t.target.part.contains("resize-handle")&&t.preventDefault())}_onHeaderTrack(e){let t=e.target;if(t.part.contains("resize-handle")){if(e.detail.state!=="start"&&!this.$.scroller.hasAttribute("column-resizing"))return;let s=t.parentElement._column;for(this.$.scroller.toggleAttribute("column-resizing",!0);s.localName==="vaadin-grid-column-group";)s=s._childColumns.slice(0).sort((h,f)=>h._order-f._order).filter(h=>!h.hidden).pop();let n=this.__isRTL,a=e.detail.x,l=s._headerCell,d=[...l.parentElement.children];if(l.offsetWidth){let h=getComputedStyle(l._content),f=10+parseInt(h.paddingLeft)+parseInt(h.paddingRight)+parseInt(h.borderLeftWidth)+parseInt(h.borderRightWidth)+parseInt(h.marginLeft)+parseInt(h.marginRight),b,C=l.offsetWidth,I=l.getBoundingClientRect();l.hasAttribute("frozen-to-end")?b=C+(n?a-I.right:I.left-a):b=C+(n?I.left-a:a-I.right),s.width=`${Math.max(f,b)}px`,s.flexGrow=0}d.slice(0,d.indexOf(l)).forEach(h=>{h._column.width=`${h.offsetWidth}px`,h._column.flexGrow=0}),this.__renderHeaderFooterDebouncer?.flush();let c=this._frozenToEndCells[0];if(c&&this.$.table.scrollWidth>this.$.table.offsetWidth){let h=c.getBoundingClientRect(),f=a-(n?h.right:h.left);(n&&f<=0||!n&&f>=0)&&(this.$.table.scrollLeft+=f)}e.detail.state==="end"&&(this.$.scroller.toggleAttribute("column-resizing",!1),this.dispatchEvent(new CustomEvent("column-resize",{detail:{resizedColumn:s}}))),this.__updateHorizontalScrollPosition()}}};var xi=class o{context;items=[];pendingRequests={};#e={};#t;#i=0;#r=0;constructor(i,e,t,r,s){this.context=i,this.pageSize=e,this.size=t,this.parentCache=r,this.parentCacheIndex=s,this.#r=t||0}get parentItem(){return this.parentCache&&this.parentCache.items[this.parentCacheIndex]}get subCaches(){return Object.values(this.#e)}get isLoading(){return Object.keys(this.pendingRequests).length>0?!0:this.subCaches.some(i=>i.isLoading)}get flatSize(){return this.#r}get pageSize(){return this.#t}set pageSize(i){this.#t=i,this.pendingRequests={},this.subCaches.forEach(e=>{e.pageSize=i})}get size(){return this.#i}set size(i){if(this.#i!==i){if(this.#i=i,this.context.placeholder!==void 0){this.items.length=i||0;for(let t=0;t<i;t++)this.items[t]||=this.context.placeholder}this.items.length>i&&(this.items.length=i||0),Object.keys(this.pendingRequests).forEach(t=>{parseInt(t)*this.pageSize>=this.size&&delete this.pendingRequests[t]})}}recalculateFlatSize(){this.#r=!this.parentItem||this.context.isExpanded(this.parentItem)?this.size+this.subCaches.reduce((i,e)=>(e.recalculateFlatSize(),i+e.flatSize),0):0}setPage(i,e){let t=i*this.pageSize;e.forEach((r,s)=>{let n=t+s;(this.size===void 0||n<this.size)&&(this.items[n]=r)})}getSubCache(i){return this.#e[i]}removeSubCache(i){delete this.#e[i]}removeSubCaches(){this.#e={}}createSubCache(i){let e=new o(this.context,this.pageSize,0,this,i);return this.#e[i]=e,e}getFlatIndex(i){let e=Math.max(0,Math.min(this.size-1,i));return this.subCaches.reduce((t,r)=>{let s=r.parentCacheIndex;return e>s?t+r.flatSize:t},e)}};function to(o,i,e=0){let t=i;for(let r of o.subCaches){let s=r.parentCacheIndex;if(t<=s)break;if(t<=s+r.flatSize)return to(r,t-s-1,e+1);t-=r.flatSize}return{cache:o,item:o.items[t],index:t,page:Math.floor(t/o.pageSize),level:e}}function io({getItemId:o},i,e,t=0,r=0){for(let s=0;s<i.items.length;s++){let n=i.items[s];if(n&&o(n)===o(e))return{cache:i,level:t,item:n,index:s,page:Math.floor(s/i.pageSize),subCache:i.getSubCache(s),flatIndex:r+i.getFlatIndex(s)}}for(let s of i.subCaches){let n=r+i.getFlatIndex(s.parentCacheIndex),a=io({getItemId:o},s,e,t+1,n+1);if(a)return a}}function ro(o,[i,...e],t=0){i===1/0&&(i=o.size-1);let r=o.getFlatIndex(i),s=o.getSubCache(i);return s?.flatSize>0&&e.length?ro(s,e,t+r+1):t+r}var ct=class extends EventTarget{host;dataProvider;dataProviderParams;isExpanded;getItemId;rootCache;placeholder;isPlaceholder;constructor(i,{size:e,pageSize:t,isExpanded:r,getItemId:s,isPlaceholder:n,placeholder:a,dataProvider:l,dataProviderParams:d}){super(),this.host=i,this.getItemId=s,this.isExpanded=r,this.placeholder=a,this.isPlaceholder=n,this.dataProvider=l,this.dataProviderParams=d,this.rootCache=this.#t(t,e)}get flatSize(){return this.rootCache.flatSize}get pageSize(){return this.rootCache.pageSize}get#e(){return{isExpanded:this.isExpanded,placeholder:this.placeholder}}isLoading(){return this.rootCache.isLoading}setPageSize(i){this.rootCache.pageSize=i}setDataProvider(i){this.dataProvider=i}recalculateFlatSize(){this.rootCache.recalculateFlatSize()}clearCache(){this.rootCache=this.#t(this.rootCache.pageSize,this.rootCache.size)}getFlatIndexContext(i){return to(this.rootCache,i)}getItemContext(i){return io({getItemId:this.getItemId},this.rootCache,i)}getFlatIndexByPath(i){return ro(this.rootCache,i)}ensureFlatIndexLoaded(i){let{cache:e,page:t,item:r}=this.getFlatIndexContext(i);this.#r(r)||this.#i(e,t)}ensureFlatIndexHierarchy(i){let{cache:e,item:t,index:r}=this.getFlatIndexContext(i);if(this.#r(t)&&this.isExpanded(t)&&!e.getSubCache(r)){let s=e.createSubCache(r);this.#i(s,0)}}loadFirstPage(){this.#i(this.rootCache,0)}_shouldLoadCachePage(i,e){return!0}#t(i,e){return new xi(this.#e,i,e)}#i(i,e){if(!this.dataProvider||i.pendingRequests[e]||!this._shouldLoadCachePage(i,e))return;let t={page:e,pageSize:i.pageSize,parentItem:i.parentItem};this.dataProviderParams&&(t={...t,...this.dataProviderParams()});let r=(s,n)=>{i.pendingRequests[e]===r&&(n!==void 0?i.size=n:t.parentItem&&(i.size=s.length),i.setPage(e,s),this.recalculateFlatSize(),this.dispatchEvent(new CustomEvent("page-received")),delete i.pendingRequests[e],this.dispatchEvent(new CustomEvent("page-loaded")))};i.pendingRequests[e]=r,this.dispatchEvent(new CustomEvent("page-requested")),this.dataProvider(t,r)}#r(i){return this.isPlaceholder?!this.isPlaceholder(i):this.placeholder?i!==this.placeholder:!!i}};var Cn=o=>class extends o{static get properties(){return{size:{type:Number,notify:!0,sync:!0},_flatSize:{type:Number,sync:!0},pageSize:{type:Number,value:50,observer:"_pageSizeChanged",sync:!0},dataProvider:{type:Object,notify:!0,observer:"_dataProviderChanged",sync:!0},loading:{type:Boolean,notify:!0,readOnly:!0,reflectToAttribute:!0},_hasData:{type:Boolean,value:!1,sync:!0},itemHasChildrenPath:{type:String,value:"children",observer:"__itemHasChildrenPathChanged",sync:!0},itemIdPath:{type:String,value:null,sync:!0},expandedItems:{type:Object,notify:!0,value:()=>[],sync:!0},__expandedKeys:{type:Object,computed:"__computeExpandedKeys(itemIdPath, expandedItems)"}}}static get observers(){return["_sizeChanged(size)","_expandedItemsChanged(expandedItems)"]}constructor(){super(),this._dataProviderController=new ct(this,{size:this.size||0,pageSize:this.pageSize,getItemId:this.getItemId.bind(this),isExpanded:this._isExpanded.bind(this),dataProvider:this.dataProvider?this.dataProvider.bind(this):null,dataProviderParams:()=>({sortOrders:this._mapSorters(),filters:this._mapFilters()})}),this._dataProviderController.addEventListener("page-requested",this._onDataProviderPageRequested.bind(this)),this._dataProviderController.addEventListener("page-received",this._onDataProviderPageReceived.bind(this)),this._dataProviderController.addEventListener("page-loaded",this._onDataProviderPageLoaded.bind(this))}_sizeChanged(e){this._dataProviderController.rootCache.size=e,this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize}__itemHasChildrenPathChanged(e,t){!t&&e==="children"||this.requestContentUpdate()}__getRowLevel(e){let{level:t}=this._dataProviderController.getFlatIndexContext(e.index);return t}__getRowItem(e){let{item:t}=this._dataProviderController.getFlatIndexContext(e.index);return t}__ensureRowItem(e){this._dataProviderController.ensureFlatIndexLoaded(e.index)}__ensureRowHierarchy(e){this._dataProviderController.ensureFlatIndexHierarchy(e.index)}getItemId(e){return this.itemIdPath?X(this.itemIdPath,e):e}_isExpanded(e){return this.__expandedKeys?.has(this.getItemId(e))}_hasChildren(e){return this.itemHasChildrenPath&&e&&!!X(this.itemHasChildrenPath,e)}_expandedItemsChanged(){this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize,this.__updateVisibleRows()}__computeExpandedKeys(e,t){let r=t||[],s=new Set;return r.forEach(n=>{s.add(this.getItemId(n))}),s}expandItem(e){this._isExpanded(e)||(this.expandedItems=[...this.expandedItems,e])}collapseItem(e){this._isExpanded(e)&&(this.expandedItems=this.expandedItems.filter(t=>!this._itemsEqual(t,e)))}_onDataProviderPageRequested(){this._setLoading(!0)}_onDataProviderPageReceived(){this._flatSize!==this._dataProviderController.flatSize&&(this._shouldLoadAllRenderedRowsAfterPageLoad=!0,this._flatSize=this._dataProviderController.flatSize),this._getRenderedRows().forEach(e=>this.__ensureRowHierarchy(e)),this._hasData=!0}_onDataProviderPageLoaded(){this._debouncerApplyCachedData=S.debounce(this._debouncerApplyCachedData,B.after(0),()=>{this._setLoading(!1);let e=this._shouldLoadAllRenderedRowsAfterPageLoad;this._shouldLoadAllRenderedRowsAfterPageLoad=!1,this._getRenderedRows().forEach(t=>{this.__updateRow(t),e&&this.__ensureRowItem(t)}),this.__scrollToPendingIndexes(),this.__dispatchPendingBodyCellFocus()}),this._dataProviderController.isLoading()||this._debouncerApplyCachedData.flush()}__debounceClearCache(){this.__clearCacheDebouncer=S.debounce(this.__clearCacheDebouncer,R,()=>this.clearCache())}clearCache(){this._dataProviderController.clearCache(),this._dataProviderController.rootCache.size=this.size||0,this._dataProviderController.recalculateFlatSize(),this._hasData=!1,this.__updateVisibleRows(),(!this.__virtualizer||!this.__virtualizer.size)&&this._dataProviderController.loadFirstPage()}_pageSizeChanged(e,t){this._dataProviderController.setPageSize(e),t!==void 0&&e!==t&&this.clearCache()}_checkSize(){this.size===void 0&&this._flatSize===0&&console.warn("The <vaadin-grid> needs the total number of items in order to display rows, which you can specify either by setting the `size` property, or by providing it to the second argument of the `dataProvider` function `callback` call.")}_dataProviderChanged(e,t){this._dataProviderController.setDataProvider(e?e.bind(this):null),t!==void 0&&this.clearCache(),this._ensureFirstPageLoaded(),this._debouncerCheckSize=S.debounce(this._debouncerCheckSize,B.after(2e3),this._checkSize.bind(this))}_ensureFirstPageLoaded(){this._hasData||this._dataProviderController.loadFirstPage()}_itemsEqual(e,t){return this.getItemId(e)===this.getItemId(t)}};var Rt={BETWEEN:"between",ON_TOP:"on-top",ON_TOP_OR_BETWEEN:"on-top-or-between",ON_GRID:"on-grid"},Ae={ON_TOP:"on-top",ABOVE:"above",BELOW:"below",EMPTY:"empty"},Sn=o=>class extends o{static get properties(){return{dropMode:{type:String,sync:!0},rowsDraggable:{type:Boolean,sync:!0},dragFilter:{type:Function,sync:!0},dropFilter:{type:Function,sync:!0},__dndAutoScrollThreshold:{value:50},__draggedItems:{value:()=>[]}}}static get observers(){return["_dragDropAccessChanged(rowsDraggable, dropMode, dragFilter, dropFilter, loading)"]}constructor(){super(),this.__onDocumentDragStart=this.__onDocumentDragStart.bind(this)}ready(){super.ready(),this.$.table.addEventListener("dragstart",this._onDragStart.bind(this)),this.$.table.addEventListener("dragend",this._onDragEnd.bind(this)),this.$.table.addEventListener("dragover",this._onDragOver.bind(this)),this.$.table.addEventListener("dragleave",this._onDragLeave.bind(this)),this.$.table.addEventListener("drop",this._onDrop.bind(this)),this.$.table.addEventListener("dragenter",e=>{this.dropMode&&(e.preventDefault(),e.stopPropagation())})}connectedCallback(){super.connectedCallback(),document.addEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}disconnectedCallback(){super.disconnectedCallback(),document.removeEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}_onDragStart(e){if(this.rowsDraggable){let t=e.target;if(t.localName==="vaadin-grid-cell-content"&&(t=st(t)?.__parentRow),!t||t.parentNode!==this.$.items)return;if(e.stopPropagation(),this.toggleAttribute("dragging-rows",!0),this._safari){let a=t.style.transform;t.style.top=/translateY\((.*)\)/u.exec(a)[1],t.style.transform="none",requestAnimationFrame(()=>{t.style.top="",t.style.transform=a})}let r=t.getBoundingClientRect();e.dataTransfer.setDragImage(t,e.clientX-r.left,e.clientY-r.top);let s=[t];this._isSelected(t._item)&&(s=this.__getViewportRows().filter(a=>this._isSelected(a._item)).filter(a=>!this.dragFilter||this.dragFilter(this.__getRowModel(a)))),this.__draggedItems=s.map(a=>a._item),e.dataTransfer.setData("text",this.__formatDefaultTransferData(s)),Tt(t,{dragstart:s.length>1?`${s.length}`:""}),this.style.setProperty("--_grid-drag-start-x",`${e.clientX-r.left+20}px`),this.style.setProperty("--_grid-drag-start-y",`${e.clientY-r.top+10}px`),requestAnimationFrame(()=>{Tt(t,{dragstart:!1}),this.style.setProperty("--_grid-drag-start-x",""),this.style.setProperty("--_grid-drag-start-y",""),this.requestContentUpdate()});let n=new CustomEvent("grid-dragstart",{detail:{draggedItems:[...this.__draggedItems],setDragData:(a,l)=>e.dataTransfer.setData(a,l),setDraggedItemsCount:a=>t.setAttribute("dragstart",a)}});n.originalEvent=e,this.dispatchEvent(n)}}_onDragEnd(e){this.toggleAttribute("dragging-rows",!1),e.stopPropagation();let t=new CustomEvent("grid-dragend");t.originalEvent=e,this.dispatchEvent(t),this.__draggedItems=[],this.requestContentUpdate()}_onDragLeave(e){this.dropMode&&(e.stopPropagation(),this._clearDragStyles())}_onDragOver(e){if(this.dropMode){if(this._dropLocation=void 0,this._dragOverItem=void 0,this.__dndAutoScroll(e.clientY)){this._clearDragStyles();return}let t=e.composedPath().find(r=>r.localName==="tr");if(this.__updateRowScrollPositionProperty(t),!this._flatSize||this.dropMode===Rt.ON_GRID)this._dropLocation=Ae.EMPTY;else if(!t||t.parentNode!==this.$.items){if(t)return;if(this.dropMode===Rt.BETWEEN||this.dropMode===Rt.ON_TOP_OR_BETWEEN)t=Array.from(this.$.items.children).filter(r=>!r.hidden).pop(),this._dropLocation=Ae.BELOW;else return}else{let r=t.getBoundingClientRect();if(this._dropLocation=Ae.ON_TOP,this.dropMode===Rt.BETWEEN){let s=e.clientY-r.top<r.bottom-e.clientY;this._dropLocation=s?Ae.ABOVE:Ae.BELOW}else this.dropMode===Rt.ON_TOP_OR_BETWEEN&&(e.clientY-r.top<r.height/3?this._dropLocation=Ae.ABOVE:e.clientY-r.top>r.height/3*2&&(this._dropLocation=Ae.BELOW))}if(t?.hasAttribute("drop-disabled")){this._dropLocation=void 0;return}e.stopPropagation(),e.preventDefault(),this._dropLocation===Ae.EMPTY?this.toggleAttribute("dragover",!0):t?(this._dragOverItem=t._item,t.getAttribute("dragover")!==this._dropLocation&&Vr(t,{dragover:this._dropLocation})):this._clearDragStyles()}}__onDocumentDragStart(e){if(e.target.contains(this)){let t=[e.target,this.$.items,this.$.scroller],r=t.map(s=>s.style.cssText);this.$.table.scrollHeight>2e4&&(this.$.scroller.style.display="none"),Gi&&(e.target.style.willChange="transform"),be&&(this.$.items.style.flexShrink=1),requestAnimationFrame(()=>{t.forEach((s,n)=>{s.style.cssText=r[n]})})}}__dndAutoScroll(e){if(this.__dndAutoScrolling)return!0;let t=this.$.header.getBoundingClientRect().bottom,r=this.$.footer.getBoundingClientRect().top,s=t-e+this.__dndAutoScrollThreshold,n=e-r+this.__dndAutoScrollThreshold,a=0;if(n>0?a=n*2:s>0&&(a=-s*2),a){let l=this.$.table.scrollTop;if(this.$.table.scrollTop+=a,l!==this.$.table.scrollTop)return this.__dndAutoScrolling=!0,setTimeout(()=>{this.__dndAutoScrolling=!1},20),!0}}__getViewportRows(){let e=this.$.header.getBoundingClientRect().bottom,t=this.$.footer.getBoundingClientRect().top;return Array.from(this.$.items.children).filter(r=>{let s=r.getBoundingClientRect();return s.bottom>e&&s.top<t})}_clearDragStyles(){this.removeAttribute("dragover"),ne(this.$.items,e=>{Vr(e,{dragover:null})})}__updateDragSourceParts(e,t){Tt(e,{"drag-source":this.__draggedItems.includes(t.item)})}_onDrop(e){if(this.dropMode&&this._dropLocation){e.stopPropagation(),e.preventDefault();let t=e.dataTransfer.types&&Array.from(e.dataTransfer.types).map(s=>({type:s,data:e.dataTransfer.getData(s)}));this._clearDragStyles();let r=new CustomEvent("grid-drop",{bubbles:e.bubbles,cancelable:e.cancelable,detail:{dropTargetItem:this._dragOverItem,dropLocation:this._dropLocation,dragData:t}});r.originalEvent=e,this.dispatchEvent(r)}}__formatDefaultTransferData(e){return e.map(t=>nt(t).filter(r=>!r.hidden).map(r=>r._content.textContent.trim()).filter(r=>r).join("	")).join(`
`)}_dragDropAccessChanged(){this.filterDragAndDrop()}filterDragAndDrop(){ne(this.$.items,e=>{e.hidden||this._filterDragAndDrop(e,this.__getRowModel(e))})}_filterDragAndDrop(e,t){let r=this.loading||e.hasAttribute("loading"),s=!this.rowsDraggable||r||this.dragFilter&&!this.dragFilter(t),n=!this.dropMode||r||this.dropFilter&&!this.dropFilter(t),a=Gi?"draggable-source":"draggable";gi(e,l=>{T(l._content,a,!s)}),Tt(e,{"drag-disabled":!!s,"drop-disabled":!!n})}};function En(o,i){if(!o||!i||o.length!==i.length)return!1;for(let e=0,t=o.length;e<t;e++)if(o[e]instanceof Array&&i[e]instanceof Array){if(!En(o[e],i[e]))return!1}else if(o[e]!==i[e])return!1;return!0}var In=o=>class extends o{static get properties(){return{_columnTree:{type:Object,sync:!0}}}ready(){super.ready(),this._addNodeObserver()}_hasColumnGroups(e){return e.some(t=>t.localName==="vaadin-grid-column-group")}_getChildColumns(e){return ot.getColumns(e)}_flattenColumnGroups(e){return e.map(t=>t.localName==="vaadin-grid-column-group"?this._getChildColumns(t):[t]).reduce((t,r)=>t.concat(r),[])}_getColumnTree(){let e=ot.getColumns(this),t=[e],r=e;for(;this._hasColumnGroups(r);)r=this._flattenColumnGroups(r),t.push(r);return t}_debounceUpdateColumnTree(){this.__updateColumnTreeDebouncer=S.debounce(this.__updateColumnTreeDebouncer,R,()=>this._updateColumnTree())}_updateColumnTree(){let e=this._getColumnTree();En(e,this._columnTree)||(this._columnTree=e)}_addNodeObserver(){this._observer=new ot(this,(e,t)=>{let r=t.flatMap(n=>n._allCells),s=n=>r.filter(a=>a?._content.contains(n)).length;this.__removeSorters(this._sorters.filter(s)),this.__removeFilters(this._filters.filter(s)),this._debounceUpdateColumnTree(),this._debouncerCheckImports=S.debounce(this._debouncerCheckImports,B.after(2e3),this._checkImports.bind(this)),this._ensureFirstPageLoaded()})}_checkImports(){["vaadin-grid-column-group","vaadin-grid-filter","vaadin-grid-filter-column","vaadin-grid-tree-toggle","vaadin-grid-selection-column","vaadin-grid-sort-column","vaadin-grid-sorter"].forEach(e=>{this.querySelector(e)&&!customElements.get(e)&&console.warn(`Make sure you have imported the required module for <${e}> element.`)})}_isColumnElement(e){return e.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(e.localName)}};var An=o=>class extends o{getEventContext(e){let t={},{cell:r}=this._getGridEventLocation(e);return r&&(t.section=["body","header","footer","details"].find(s=>r.part.contains(`${s}-cell`)),r._column&&(t.column=r._column),(t.section==="body"||t.section==="details")&&Object.assign(t,this.__getRowModel(r.__parentRow))),t}};var kn=o=>class extends o{static get properties(){return{_filters:{type:Array,value:()=>[]}}}constructor(){super(),this._filterChanged=this._filterChanged.bind(this),this.addEventListener("filter-changed",this._filterChanged)}_filterChanged(e){e.stopPropagation(),this.__addFilter(e.target),this.__applyFilters()}__removeFilters(e){e.length!==0&&(this._filters=this._filters.filter(t=>e.indexOf(t)<0),this.__applyFilters())}__addFilter(e){this._filters.indexOf(e)===-1&&this._filters.push(e)}__applyFilters(){this.dataProvider&&this.isAttached&&this.clearCache()}_mapFilters(){return this._filters.map(e=>({path:e.path,value:e.value}))}};function wi(o){return o instanceof HTMLTableRowElement}function Lt(o){return o instanceof HTMLTableCellElement}function je(o){return o.classList.contains("details-cell")}var Tn=o=>class extends o{static get properties(){return{_headerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_itemsFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_footerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_navigatingIsHidden:Boolean,_focusedItemIndex:{type:Number,value:0},_focusedColumnOrder:Number,_focusedCell:{type:Object,observer:"_focusedCellChanged",sync:!0},interacting:{type:Boolean,value:!1,reflectToAttribute:!0,readOnly:!0,observer:"_interactingChanged"}}}get __rowFocusMode(){return[this._headerFocusable,this._itemsFocusable,this._footerFocusable].some(wi)}set __rowFocusMode(e){["_itemsFocusable","_footerFocusable","_headerFocusable"].forEach(t=>{let r=this[t];if(e){let s=r?.parentElement;Lt(r)?this[t]=s:Lt(s)&&(this[t]=s.parentElement)}else if(!e&&wi(r)){let s=r.firstElementChild;this[t]=s._focusButton||s}})}get _visibleItemsCount(){return this._lastVisibleIndex-this._firstVisibleIndex-1}ready(){super.ready(),!(this._ios||this._android)&&(this.addEventListener("keydown",this._onKeyDown),this.addEventListener("keyup",this._onKeyUp),this.addEventListener("focusin",this._onFocusIn),this.addEventListener("focusout",this._onFocusOut),this.$.table.addEventListener("focusin",this._onContentFocusIn.bind(this)),this.addEventListener("mousedown",()=>{this.toggleAttribute("navigating",!1),this._isMousedown=!0,this._focusedColumnOrder=void 0}),this.addEventListener("mouseup",()=>{this._isMousedown=!1}))}_focusableChanged(e,t){t?.setAttribute("tabindex","-1"),e&&this._updateGridSectionFocusTarget(e)}_focusedCellChanged(e,t){t&&_e(t,"focused-cell",!1),e&&_e(e,"focused-cell",!0)}_interactingChanged(){this._updateGridSectionFocusTarget(this._headerFocusable),this._updateGridSectionFocusTarget(this._itemsFocusable),this._updateGridSectionFocusTarget(this._footerFocusable)}__updateItemsFocusable(){if(!this._itemsFocusable)return;let e=this.shadowRoot.activeElement===this._itemsFocusable;this._getRenderedRows().forEach(t=>{if(t.index===this._focusedItemIndex)if(this.__rowFocusMode)this._itemsFocusable=t;else{let r=this._itemsFocusable.parentElement,s=this._itemsFocusable;if(r){Lt(r)&&(s=r,r=r.parentElement);let n=[...r.children].indexOf(s);this._itemsFocusable=this.__getFocusable(t,t.children[n])}}}),e&&this._itemsFocusable.focus()}_onKeyDown(e){let t=e.key,r;switch(t){case"ArrowUp":case"ArrowDown":case"ArrowLeft":case"ArrowRight":case"PageUp":case"PageDown":case"Home":case"End":r="Navigation";break;case"Enter":case"Escape":case"F2":r="Interaction";break;case"Tab":r="Tab";break;case" ":r="Space";break;default:break}this._detectInteracting(e),this.interacting&&r!=="Interaction"&&(r=void 0),r&&this[`_on${r}KeyDown`](e,t)}__ensureFlatIndexInViewport(e){let t=[...this.$.items.children].find(r=>r.index===e);t?this.__scrollIntoViewport(t):this._scrollToFlatIndex(e)}__isRowExpandable(e){return this._hasChildren(e._item)&&!this._isExpanded(e._item)}__isRowCollapsible(e){return this._isExpanded(e._item)}_onNavigationKeyDown(e,t){e.preventDefault();let r=this.__isRTL,s=e.composedPath().find(wi),n=e.composedPath().find(Lt),a=0,l=0;switch(t){case"ArrowRight":a=r?-1:1;break;case"ArrowLeft":a=r?1:-1;break;case"Home":this.__rowFocusMode||e.ctrlKey?l=-1/0:a=-1/0;break;case"End":this.__rowFocusMode||e.ctrlKey?l=1/0:a=1/0;break;case"ArrowDown":l=1;break;case"ArrowUp":l=-1;break;case"PageDown":if(this.$.items.contains(s)){let h=this.__getIndexInGroup(s,this._focusedItemIndex);this._scrollToFlatIndex(h)}l=this._visibleItemsCount;break;case"PageUp":l=-this._visibleItemsCount;break;default:break}if(this.__rowFocusMode&&!s||!this.__rowFocusMode&&!n)return;let d=r?"ArrowLeft":"ArrowRight",c=r?"ArrowRight":"ArrowLeft";if(t===d){if(this.__rowFocusMode){if(this.__isRowExpandable(s)){this.expandItem(s._item);return}this.__rowFocusMode=!1,this._onCellNavigation(s.firstElementChild,0,0);return}}else if(t===c){if(this.__rowFocusMode){if(this.__isRowCollapsible(s)){this.collapseItem(s._item);return}}else if(n===s.firstElementChild||je(n)){this.__rowFocusMode=!0,this._onRowNavigation(s,0);return}}this.__rowFocusMode?this._onRowNavigation(s,l):this._onCellNavigation(n,a,l)}_onRowNavigation(e,t){let{dstRow:r}=this.__navigateRows(t,e);r?.focus()}__getIndexInGroup(e,t){let r=e.parentNode;return r===this.$.items?t??e.index:[...r.children].indexOf(e)}__navigateRows(e,t,r){let s=this.__getIndexInGroup(t,this._focusedItemIndex),n=t.parentNode,a=(n===this.$.items?this._flatSize:n.children.length)-1,l=Math.max(0,Math.min(s+e,a));if(n!==this.$.items){if(l>s)for(;l<a&&n.children[l].hidden;)l+=1;else if(l<s)for(;l>0&&n.children[l].hidden;)l-=1;return this.toggleAttribute("navigating",!0),{dstRow:n.children[l]}}let d=!1;if(r){let c=je(r);if(n===this.$.items){let h=t._item,{item:f}=this._dataProviderController.getFlatIndexContext(l);c?d=e===0:d=e===1&&this._isDetailsOpened(h)||e===-1&&l!==s&&this._isDetailsOpened(f),d!==c&&(e===1&&d||e===-1&&!d)&&(l=s)}}return this.__ensureFlatIndexInViewport(l),this._focusedItemIndex=l,this.toggleAttribute("navigating",!0),{dstRow:[...n.children].find(c=>!c.hidden&&c.index===l),dstIsRowDetails:d}}_onCellNavigation(e,t,r){let s=e.parentNode,{dstRow:n,dstIsRowDetails:a}=this.__navigateRows(r,s,e);if(!n)return;let l=je(e),d=s.parentNode;if(this._focusedColumnOrder===void 0&&(l?this._focusedColumnOrder=0:this._focusedColumnOrder=e._column._order),a)[...n.children].find(je).focus();else{let c=this.__getIndexInGroup(n,this._focusedItemIndex),h=this._getColumns(d,c).filter(A=>!A.hidden),f=h.map(A=>A._order).sort((A,j)=>A-j),b=f.length-1,C=f.indexOf(f.slice(0).sort((A,j)=>Math.abs(A-this._focusedColumnOrder)-Math.abs(j-this._focusedColumnOrder))[0]),I=r===0&&l?C:Math.max(0,Math.min(C+t,b));I!==C&&(this._focusedColumnOrder=void 0);let V=h.find(A=>A._order===f[I]),F;if(this.$.items.contains(e)){let A=[...this.$.sizer.children].find(j=>j._column===V);this._lazyColumns&&(this.__isColumnInViewport(A._column)||A.scrollIntoView(),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition()),F=[...n.children].find(j=>j._column===A._column),this._scrollHorizontallyToCell(F)}else F=[...n.children].find(A=>A._column.contains(V)),this._scrollHorizontallyToCell(F);F.focus({preventScroll:!0})}}_onInteractionKeyDown(e,t){let r=e.composedPath()[0],s=r.localName==="input"&&!/^(button|checkbox|color|file|image|radio|range|reset|submit)$/iu.test(r.type),n;switch(t){case"Enter":n=this.interacting?!s:!0;break;case"Escape":n=!1;break;case"F2":n=!this.interacting;break;default:break}let{cell:a}=this._getGridEventLocation(e);if(this.interacting!==n&&a!==null)if(n){let l=a._content.querySelector("[focus-target]")||[...a._content.querySelectorAll("*")].find(d=>this._isFocusable(d));l&&(e.preventDefault(),l.focus(),this._setInteracting(!0),this.toggleAttribute("navigating",!1))}else e.preventDefault(),this._focusedColumnOrder=void 0,a.focus(),this._setInteracting(!1),this.toggleAttribute("navigating",!0);t==="Escape"&&this._hideTooltip(!0)}_predictFocusStepTarget(e,t){this._debounceColumnContentVisibility?.flush();let r=[this.$.table,this._headerFocusable,this.__emptyState?this.$.emptystatecell:this._itemsFocusable,this._footerFocusable,this.$.focusexit],s=r.indexOf(e);for(s+=t;s>=0&&s<=r.length-1;){let l=r[s];if(l&&!this.__rowFocusMode&&(l=r[s].parentNode),!l||l.hidden)s+=t;else break}let n=r[s],a=Lt(n?.parentElement)?n.parentElement:n;if(n&&!this.__isHorizontallyInViewport(a)){let l=this._getColumnsInOrder().find(d=>this.__isColumnInViewport(d));l&&(n===this._headerFocusable?n=l._headerCell:n===this._itemsFocusable?n=[...a.parentElement.children].find(c=>c._column===l):n===this._footerFocusable&&(n=l._footerCell))}return n}_onTabKeyDown(e){let t=this._predictFocusStepTarget(e.composedPath()[0],e.shiftKey?-1:1);t&&(e.stopPropagation(),t===this._itemsFocusable&&(this.__ensureFlatIndexInViewport(this._focusedItemIndex),this.__updateItemsFocusable(),t=this._itemsFocusable),t.focus(),t!==this.$.table&&t!==this.$.focusexit&&e.preventDefault(),this.toggleAttribute("navigating",!0))}_onSpaceKeyDown(e){e.preventDefault();let t=e.composedPath()[0],r=wi(t);(r||!t._content||!t._content.firstElementChild)&&this.dispatchEvent(new CustomEvent(r?"row-activate":"cell-activate",{detail:{model:this.__getRowModel(r?t:t.parentElement)}}))}_onKeyUp(e){if(!/^( |SpaceBar)$/u.test(e.key)||this.interacting)return;e.preventDefault();let t=e.composedPath()[0],r=t._content?.firstElementChild||t,s=this.hasAttribute("navigating"),n=new MouseEvent("click",{shiftKey:e.shiftKey,bubbles:!0,composed:!0,cancelable:!0});n.skipCellActivate=r===t,r.dispatchEvent(n),this.toggleAttribute("navigating",s)}_onFocusIn(e){this._isMousedown||this.toggleAttribute("navigating",!0);let t=e.composedPath()[0];t===this.$.table||t===this.$.focusexit?(this._isMousedown||this._predictFocusStepTarget(t,t===this.$.table?1:-1).focus(),this._setInteracting(!1)):this._detectInteracting(e)}_onFocusOut(e){this.toggleAttribute("navigating",!1),this._detectInteracting(e),this._hideTooltip(),this._focusedCell=null}_onContentFocusIn(e){let{section:t,cell:r,row:s}=this._getGridEventLocation(e);if(!(!r&&!this.__rowFocusMode)&&(this._detectInteracting(e),t&&(r||s)))if(this._activeRowGroup=t,t===this.$.header?this._headerFocusable=this.__getFocusable(s,r):t===this.$.items?(this._itemsFocusable=this.__getFocusable(s,r),this._focusedItemIndex=s.index):t===this.$.footer&&(this._footerFocusable=this.__getFocusable(s,r)),r){let n=this.getEventContext(e);this.__pendingBodyCellFocus=this.loading&&n.section==="body",!this.__pendingBodyCellFocus&&r!==this.$.emptystatecell&&r.dispatchEvent(new CustomEvent("cell-focus",{bubbles:!0,composed:!0,detail:{context:n}})),this._focusedCell=r._focusButton||r,K()&&e.target===r&&this._showTooltip(e)}else this._focusedCell=null}__dispatchPendingBodyCellFocus(){this.__pendingBodyCellFocus&&this.shadowRoot.activeElement===this._itemsFocusable&&this._itemsFocusable.dispatchEvent(new Event("focusin",{bubbles:!0,composed:!0}))}__getFocusable(e,t){return this.__rowFocusMode?e:t._focusButton||t}_detectInteracting(e){let t=e.composedPath().some(r=>r.localName==="slot"&&this.shadowRoot.contains(r));this._setInteracting(t),this.__updateHorizontalScrollPosition()}_updateGridSectionFocusTarget(e){if(!e)return;let t=this._getGridSectionFromFocusTarget(e),r=this.interacting&&t===this._activeRowGroup;e.tabIndex=r?-1:0}_preventScrollerRotatingCellFocus(){this._activeRowGroup===this.$.items&&(this.__preventScrollerRotatingCellFocusDebouncer=S.debounce(this.__preventScrollerRotatingCellFocusDebouncer,G,()=>{let e=this._activeRowGroup===this.$.items;this._getRenderedRows().some(r=>r.index===this._focusedItemIndex)?(this.__updateItemsFocusable(),e&&!this.__rowFocusMode&&(this._focusedCell=this._itemsFocusable),this._navigatingIsHidden&&(this.toggleAttribute("navigating",!0),this._navigatingIsHidden=!1)):e&&(this._focusedCell=null,this.hasAttribute("navigating")&&(this._navigatingIsHidden=!0,this.toggleAttribute("navigating",!1)))}))}_getColumns(e,t){let r=this._columnTree.length-1;return e===this.$.header?r=t:e===this.$.footer&&(r=this._columnTree.length-1-t),this._columnTree[r]}__isValidFocusable(e){return this.$.table.contains(e)&&e.offsetHeight}_resetKeyboardNavigation(){if(!this.$&&this.performUpdate&&this.performUpdate(),["header","footer"].forEach(e=>{if(!this.__isValidFocusable(this[`_${e}Focusable`])){let t=[...this.$[e].children].find(s=>s.offsetHeight),r=t?[...t.children].find(s=>!s.hidden):null;t&&r&&(this[`_${e}Focusable`]=this.__getFocusable(t,r))}}),!this.__isValidFocusable(this._itemsFocusable)&&this.$.items.firstElementChild){let e=this.__getFirstVisibleItem(),t=e?[...e.children].find(r=>!r.hidden):null;t&&e&&(this._focusedColumnOrder=void 0,this._itemsFocusable=this.__getFocusable(e,t))}else this.__updateItemsFocusable()}_scrollHorizontallyToCell(e){if(e.hasAttribute("frozen")||e.hasAttribute("frozen-to-end")||je(e))return;let t=e.getBoundingClientRect(),r=e.parentNode,s=Array.from(r.children).indexOf(e),n=this.$.table.getBoundingClientRect(),a=this.$.table.clientWidth-this.$.table.offsetWidth,l=n.left-(this.__isRTL?a:0),d=n.right+(this.__isRTL?0:a);for(let c=s-1;c>=0;c--){let h=r.children[c];if(!(h.hasAttribute("hidden")||je(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){l=h.getBoundingClientRect().right;break}}for(let c=s+1;c<r.children.length;c++){let h=r.children[c];if(!(h.hasAttribute("hidden")||je(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){d=h.getBoundingClientRect().left;break}}t.left<l&&(this.$.table.scrollLeft+=t.left-l),t.right>d&&(this.$.table.scrollLeft+=t.right-d)}_getGridEventLocation(e){let t=e.__composedPath||e.composedPath(),r=t.indexOf(this.$.table),s=r>=1?t[r-1]:null,n=r>=2?t[r-2]:null,a=r>=3?t[r-3]:null;return{section:s,row:n,cell:a}}_getGridSectionFromFocusTarget(e){return e===this._headerFocusable?this.$.header:e===this._itemsFocusable?this.$.items:e===this._footerFocusable?this.$.footer:null}};var Pn=o=>class extends o{static get properties(){return{__hostVisible:{type:Boolean,value:!1},__tableRect:Object,__headerRect:Object,__itemsRect:Object,__footerRect:Object}}ready(){super.ready();let i=new ResizeObserver(e=>{e.findLast(({target:l})=>l===this)&&(this.__hostVisible=this.checkVisibility());let r=e.findLast(({target:l})=>l===this.$.table);r&&(this.__tableRect=r.contentRect);let s=e.findLast(({target:l})=>l===this.$.header);s&&(this.__headerRect=s.contentRect);let n=e.findLast(({target:l})=>l===this.$.items);n&&(this.__itemsRect=n.contentRect);let a=e.findLast(({target:l})=>l===this.$.footer);a&&(this.__footerRect=a.contentRect)});i.observe(this),i.observe(this.$.table),i.observe(this.$.header),i.observe(this.$.items),i.observe(this.$.footer)}};var Mn=o=>class extends o{static get properties(){return{detailsOpenedItems:{type:Array,value:()=>[],sync:!0},rowDetailsRenderer:{type:Function,sync:!0},__detailsOpenedKeys:{type:Object,computed:"__computeDetailsOpenedKeys(itemIdPath, detailsOpenedItems)"}}}static get observers(){return["_detailsOpenedItemsChanged(detailsOpenedItems, rowDetailsRenderer, itemIdPath)","_rowDetailsRendererChanged(rowDetailsRenderer)"]}ready(){super.ready(),this._detailsCellResizeObserver=new ResizeObserver(e=>{e.forEach(({target:t})=>{this._updateDetailsCellHeight(t.parentElement)})})}_rowDetailsRendererChanged(e){this._columnTree&&this._getRenderedRows().forEach(t=>{(!!t.querySelector(".details-cell")!==!!e||t.hasAttribute("details-opened"))&&this.__updateRow(t)})}_detailsOpenedItemsChanged(e,t){this._getRenderedRows().forEach(r=>{r.hasAttribute("details-opened")!==!!(t&&this._isDetailsOpened(r._item))&&this.__updateRow(r)})}_updateDetailsCellHeight(e){this.__updateDetailsRowPadding(e),requestAnimationFrame(()=>this.__updateDetailsRowPadding(e))}__updateDetailsRowPadding(e){let t=e.querySelector(".details-cell");!t||t.hidden?e.style.removeProperty("padding-bottom"):e.style.setProperty("padding-bottom",`${t.offsetHeight}px`)}_isDetailsOpened(e){return this.__detailsOpenedKeys?.has(this.getItemId(e))}__computeDetailsOpenedKeys(e,t){let r=t||[],s=new Set;return r.forEach(n=>{s.add(this.getItemId(n))}),s}openItemDetails(e){this._isDetailsOpened(e)||(this.detailsOpenedItems=[...this.detailsOpenedItems,e])}closeItemDetails(e){this._isDetailsOpened(e)&&(this.detailsOpenedItems=this.detailsOpenedItems.filter(t=>!this._itemsEqual(t,e)))}};function ut(o,i){let{scrollLeft:e}=o;return i!=="rtl"?e:o.scrollWidth-o.clientWidth+e}function $n(o,i,e){i!=="rtl"?o.scrollLeft=e:o.scrollLeft=o.clientWidth-o.scrollWidth+e}var ke=class{#e;#t;#i;constructor(i,e){this.host=i,this.scrollTarget=e||i}hostConnected(){this.initialized||(this.initialized=!0,this.observe())}observe(){let{host:i}=this;this.#e=new ResizeObserver(()=>this.#r()),this.#e.observe(i),[...i.children].forEach(e=>{this.#e.observe(e)}),this.#t=new MutationObserver(e=>{e.forEach(({addedNodes:t,removedNodes:r})=>{t.forEach(s=>{s.nodeType===Node.ELEMENT_NODE&&this.#e.observe(s)}),r.forEach(s=>{s.nodeType===Node.ELEMENT_NODE&&this.#e.unobserve(s)}),t.length===0&&r.length>0&&this.#o({sync:!0})})}),this.#t.observe(i,{childList:!0}),this.scrollTarget.addEventListener("scroll",this.#s)}#r(){this.#o({sync:!1})}#s=()=>{this.#o({sync:!0})};#o({sync:i}){cancelAnimationFrame(this.#i);let e=this.#a();i?this.#n(e):this.#i=requestAnimationFrame(()=>this.#n(e))}#a(){let i=this.scrollTarget,e="";i.scrollTop>0&&(e+=" top"),Math.ceil(i.scrollTop)<Math.ceil(i.scrollHeight-i.clientHeight)&&(e+=" bottom");let t=Math.abs(i.scrollLeft);return t>0&&(e+=" start"),Math.ceil(t)<Math.ceil(i.scrollWidth-i.clientWidth)&&(e+=" end"),{overflow:e.trim()}}#n({overflow:i}){T(this.host,"overflow",i)}};var zn={SCROLLING:500,UPDATE_CONTENT_VISIBILITY:100},On=o=>class extends o{static get properties(){return{columnRendering:{type:String,value:"eager",sync:!0},_frozenCells:{type:Array,value:()=>[]},_frozenToEndCells:{type:Array,value:()=>[]}}}static get observers(){return["__columnRenderingChanged(_columnTree, columnRendering)"]}get _scrollLeft(){return this.$.table.scrollLeft}get _lazyColumns(){return this.columnRendering==="lazy"}ready(){super.ready(),this.scrollTarget=this.$.table,this.$.items.addEventListener("focusin",e=>{let t=e.composedPath(),r=t[t.indexOf(this.$.items)-1];if(r&&!this._isMousedown){let s=this.$.table.clientHeight,n=this.$.header.clientHeight,a=this.$.footer.clientHeight,l=s-n-a,c=r.clientHeight>l?t[0]:r;this.__scrollIntoViewport(c)}}),this.$.table.addEventListener("scroll",()=>this._afterScroll()),this.__overflowController=new ke(this,this.$.table),this.addController(this.__overflowController)}updated(e){super.updated(e),e.has("dir")&&([this.$.header,this.$.items,this.$.footer,...this._frozenToEndCells].forEach(t=>{t.style.transform=""}),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition())}scrollToIndex(...e){if(!this.clientHeight||!this._columnTree){this.__pendingScrollToIndexes=e;return}let t;for(;t!==(t=this._dataProviderController.getFlatIndexByPath(e));)this._scrollToFlatIndex(t);this._dataProviderController.isLoading()&&(this.__pendingScrollToIndexes=e)}_scrollToFlatIndex(e){e=Math.min(this._flatSize-1,Math.max(0,e)),this.__virtualizer.scrollToIndex(e);let t=[...this.$.items.children].find(r=>r.index===e);this.__scrollIntoViewport(t)}scrollToColumn(e){if(!this._columnTree){this.__pendingScrollToColumn=e;return}let t=this._getColumnsInOrder(),r;if(typeof e=="number"){if(r=t[e],!r){console.warn(`Column index ${e} is out of bounds`);return}}else if(r=e,!t.includes(r)){console.warn("Column is not a visible column of this grid");return}r.frozen||r.frozenToEnd||(this._scrollHorizontallyToCell(r._headerCell),this.__updateHorizontalScrollPosition(),this.__updateColumnsBodyContentHidden())}__scrollToPendingIndexes(){if(this.__pendingScrollToIndexes){let e=this.__pendingScrollToIndexes;delete this.__pendingScrollToIndexes,this.scrollToIndex(...e)}}__scrollToPendingColumn(){if(this.__pendingScrollToColumn!==void 0){let e=this.__pendingScrollToColumn;delete this.__pendingScrollToColumn,this.scrollToColumn(e)}}__scrollIntoViewport(e){if(!e)return;let t=e.getBoundingClientRect(),r=getComputedStyle(e),s=t.top+parseInt(r.scrollMarginTop||0),n=t.bottom+parseInt(r.scrollMarginBottom||0),a=this.$.footer.getBoundingClientRect().top,l=this.$.header.getBoundingClientRect().bottom;n>a?this.$.table.scrollTop+=n-a:s<l&&(this.$.table.scrollTop-=l-s)}_scheduleScrolling(){this.$.scroller.toggleAttribute("scrolling",!0),this._debounceScrolling=S.debounce(this._debounceScrolling,B.after(zn.SCROLLING),()=>{this.$.scroller.toggleAttribute("scrolling",!1)})}_afterScroll(){this.__updateHorizontalScrollPosition(),this.hasAttribute("reordering")||this._scheduleScrolling(),this.hasAttribute("navigating")||this._hideTooltip(!0),this._debounceColumnContentVisibility=S.debounce(this._debounceColumnContentVisibility,B.after(zn.UPDATE_CONTENT_VISIBILITY),()=>{this._lazyColumns&&this.__cachedScrollLeft!==this._scrollLeft&&(this.__cachedScrollLeft=this._scrollLeft,this.__updateColumnsBodyContentHidden())})}__updateColumnsBodyContentHidden(){if(!this._columnTree||!this._areSizerCellsAssigned())return;this.__scrollToPendingColumn();let e=this._getColumnsInOrder(),t=[];if(e.forEach(r=>{let s=this._lazyColumns&&!this.__isColumnInViewport(r);r._bodyContentHidden!==s&&t.push(r),r._bodyContentHidden=s}),t.length>0&&([...this.$.items.children].forEach(r=>{this.__updateRow(r,{skipRenderers:!0})}),t.forEach(r=>{r.performUpdate?.()}),this._frozenCellsChanged()),this._lazyColumns){let r=[...e].reverse().find(a=>a.frozen),s=this.__getColumnEnd(r),n=e.find(a=>!a.frozen&&!a._bodyContentHidden);this.__lazyColumnsStart=this.__getColumnStart(n)-s,this.$.items.style.setProperty("--_grid-lazy-columns-start",`${this.__lazyColumnsStart}px`),this._resetKeyboardNavigation()}}__getColumnEnd(e){return e?e._sizerCell.offsetLeft+(this.__isRTL?0:e._sizerCell.offsetWidth):this.__isRTL?this.$.table.clientWidth:0}__getColumnStart(e){return e?e._sizerCell.offsetLeft+(this.__isRTL?e._sizerCell.offsetWidth:0):this.__isRTL?this.$.table.clientWidth:0}__isColumnInViewport(e){return e.frozen||e.frozenToEnd?!0:this.__isHorizontallyInViewport(e._sizerCell)}__isHorizontallyInViewport(e){return e.offsetLeft+e.offsetWidth>=this._scrollLeft&&e.offsetLeft<=this._scrollLeft+this.clientWidth}__columnRenderingChanged(e,t){T(this.$.scroller,"column-rendering",t!=="eager"&&t),this.__updateColumnsBodyContentHidden()}_frozenCellsChanged(){this._debouncerCacheElements=S.debounce(this._debouncerCacheElements,R,()=>{Array.from(this.shadowRoot.querySelectorAll(".cell")).forEach(e=>{e.style.transform=""}),this._frozenCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen]")),this._frozenToEndCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen-to-end]")),this.__updateHorizontalScrollPosition()}),this._debounceUpdateFrozenColumn()}_debounceUpdateFrozenColumn(){this.__debounceUpdateFrozenColumn=S.debounce(this.__debounceUpdateFrozenColumn,R,()=>this._updateFrozenColumn())}_updateFrozenColumn(){if(!this._columnTree)return;let e=this._columnTree.at(-1).slice(0);e.sort((s,n)=>s._order-n._order);let t,r;for(let s=0;s<e.length;s++){let n=e[s];n._lastFrozen=!1,n._firstFrozenToEnd=!1,r===void 0&&n.frozenToEnd&&!n.hidden&&(r=s),n.frozen&&!n.hidden&&(t=s)}t!==void 0&&(e[t]._lastFrozen=!0),r!==void 0&&(e[r]._firstFrozenToEnd=!0),this.__updateColumnsBodyContentHidden()}__updateHorizontalScrollPosition(){if(!this._columnTree)return;let e=this.$.table.scrollWidth,t=this.$.table.clientWidth,r=Math.max(0,this.$.table.scrollLeft),s=ut(this.$.table,this.getAttribute("dir")),n=`translate(${-r}px, 0)`;this.$.header.style.transform=n,this.$.footer.style.transform=n,this.$.items.style.transform=n;let a=this.__isRTL?s+t-e:r;this.__horizontalScrollPosition=a;let l=`translate(${a}px, 0)`;this._frozenCells.forEach(I=>{I.style.transform=l});let d=this.__isRTL?s:r+t-e,c=`translate(${d}px, 0)`,h=c;if(this._lazyColumns&&this._areSizerCellsAssigned()){let I=this._getColumnsInOrder(),V=[...I].reverse().find(le=>!le.frozenToEnd&&!le._bodyContentHidden),F=this.__getColumnEnd(V),A=I.find(le=>le.frozenToEnd),j=this.__getColumnStart(A);h=`translate(${d+(j-F)+this.__lazyColumnsStart}px, 0)`}this._frozenToEndCells.forEach(I=>{this.$.items.contains(I)?I.style.transform=h:I.style.transform=c});let f=this.shadowRoot.querySelector(".row:focus");f&&this.__updateRowScrollPositionProperty(f);let b=this.$.header.querySelector(".last-header-row");b&&this.__updateRowScrollPositionProperty(b);let C=this.$.footer.querySelector(".first-footer-row");C&&this.__updateRowScrollPositionProperty(C)}__updateRowScrollPositionProperty(e){if(!(e instanceof HTMLTableRowElement))return;let t=`${this.__horizontalScrollPosition}px`;e.style.getPropertyValue("--_grid-horizontal-scroll-position")!==t&&e.style.setProperty("--_grid-horizontal-scroll-position",t)}_areSizerCellsAssigned(){return this._getColumnsInOrder().every(e=>e._sizerCell)}};var Rn=o=>class extends o{static get properties(){return{selectedItems:{type:Object,notify:!0,value:()=>[],sync:!0},isItemSelectable:{type:Function,sync:!0},__selectedKeys:{type:Object,computed:"__computeSelectedKeys(itemIdPath, selectedItems)"}}}static get observers(){return["__selectedItemsChanged(itemIdPath, selectedItems, isItemSelectable)"]}_isSelected(e){return this.__selectedKeys.has(this.getItemId(e))}__isItemSelectable(e){return!this.isItemSelectable||!e?!0:this.isItemSelectable(e)}selectItem(e){this._isSelected(e)||(this.selectedItems=[...this.selectedItems,e])}deselectItem(e){this._isSelected(e)&&(this.selectedItems=this.selectedItems.filter(t=>!this._itemsEqual(t,e)))}updated(e){super.updated(e),e.has("isItemSelectable")&&this.dispatchEvent(new CustomEvent("is-item-selectable-changed"))}__selectedItemsChanged(){this._getRenderedRows().forEach(e=>{(e.hasAttribute("selected")!==this._isSelected(e._item)||e.hasAttribute("nonselectable")!==!this.__isItemSelectable(e._item))&&this.__updateRow(e)})}__computeSelectedKeys(e,t){let r=t||[],s=new Set;return r.forEach(n=>{s.add(this.getItemId(n))}),s}};var Ln="prepend",Dn=o=>class extends o{static get properties(){return{multiSort:{type:Boolean,value:!1},multiSortPriority:{type:String,value:()=>Ln},multiSortOnShiftClick:{type:Boolean,value:!1},_sorters:{type:Array,value:()=>[]},_previousSorters:{type:Array,value:()=>[]}}}static setDefaultMultiSortPriority(e){Ln=["append","prepend"].includes(e)?e:"prepend"}ready(){super.ready(),this.addEventListener("sorter-changed",this._onSorterChanged)}_onSorterChanged(e){let t=e.target;e.stopPropagation(),t._grid=this,this.__updateSorter(t,e.detail.shiftClick,e.detail.fromSorterClick),this.__applySorters()}__removeSorters(e){e.length!==0&&(this._sorters=this._sorters.filter(t=>!e.includes(t)),this.__applySorters())}__updateSortOrders(){this._sorters.forEach(t=>{t._order=null});let e=this._getActiveSorters();e.length>1&&e.forEach((t,r)=>{t._order=r})}__updateSorter(e,t,r){if(!e.direction&&!this._sorters.includes(e))return;e._order=null;let s=this._sorters.filter(n=>n!==e);this.multiSort&&(!this.multiSortOnShiftClick||!r)||this.multiSortOnShiftClick&&t?this.multiSortPriority==="append"?this._sorters=[...s,e]:this._sorters=[e,...s]:(e.direction||this.multiSortOnShiftClick)&&(this._sorters=e.direction?[e]:[],s.forEach(n=>{n._order=null,n.direction=null}))}__applySorters(){this.__updateSortOrders(),this.dataProvider&&this.isAttached&&JSON.stringify(this._previousSorters)!==JSON.stringify(this._mapSorters())&&this.__debounceClearCache(),this.__a11yUpdateSorters(),this._previousSorters=this._mapSorters()}_getActiveSorters(){return this._sorters.filter(e=>e.direction&&e.isConnected)}_mapSorters(){return this._getActiveSorters().map(e=>({path:e.path,direction:e.direction}))}};var Fn=o=>class extends o{static get properties(){return{cellPartNameGenerator:{type:Function,sync:!0}}}static get observers(){return["__cellPartNameGeneratorChanged(cellPartNameGenerator)"]}__cellPartNameGeneratorChanged(){this.generateCellPartNames()}generateCellPartNames(){ne(this.$.items,e=>{e.hidden||this.__renderBodyRow(e)})}};var Bn=o=>class extends yn(fn(Cn(In(ln(bn(hn(On(Rn(Dn(Mn(Tn(dn(kn(xn(wn(An(Sn(Fn(et(Pn(o))))))))))))))))))))){#e=[];static get observers(){return["_columnTreeChanged(_columnTree)","_flatSizeChanged(_flatSize, __virtualizer, _hasData, _columnTree)"]}static get properties(){return{_safari:{type:Boolean,value:be},_ios:{type:Boolean,value:ie},_android:{type:Boolean,value:bt},_touchDevice:{type:Boolean,value:de},allRowsVisible:{type:Boolean,value:!1,reflectToAttribute:!0},isAttached:{value:!1},__hasEmptyStateContent:{type:Boolean,value:!1},__emptyState:{type:Boolean,computed:"__computeEmptyState(_flatSize, __hasEmptyStateContent)"}}}get _firstVisibleIndex(){return this.__getFirstVisibleItem()?.index}get _lastVisibleIndex(){return this.__getLastVisibleItem()?.index}constructor(){super(),this.__onCellMouseEnter=this.__onCellMouseEnter.bind(this),this.__onCellMouseLeave=this.__onCellMouseLeave.bind(this),this.__onCellMouseDown=this.__onCellMouseDown.bind(this),this.__onCellKeyDown=this.__onCellKeyDown.bind(this)}connectedCallback(){super.connectedCallback(),this.isAttached=!0,this.__virtualizer.hostConnected()}disconnectedCallback(){super.disconnectedCallback(),this.isAttached=!1,this._hideTooltip(!0)}__getFirstVisibleItem(){return this._getRenderedRows().find(i=>this._isInViewport(i))}__getLastVisibleItem(){return this._getRenderedRows().reverse().find(i=>this._isInViewport(i))}_isInViewport(i){let e=this.$.table.getBoundingClientRect(),t=i.getBoundingClientRect(),r=this.$.header.getBoundingClientRect().height,s=this.$.footer.getBoundingClientRect().height;return t.bottom>e.top+r&&t.top<e.bottom-s}_getRenderedRows(){return Array.from(this.$.items.children).filter(i=>!i.hidden).sort((i,e)=>i.index-e.index)}_getRowContainingNode(i){return st(i)?.parentElement}_isItemAssignedToRow(i,e){let t=this.__getRowModel(e);return this.getItemId(i)===this.getItemId(t.item)}ready(){super.ready(),fi(this,""),fi(this.$.scroller,""),this.__virtualizer=new lt({createElements:i=>this.__createVirtualizerElements(i),updateElement:(i,e)=>{this.__updateVirtualizerElement(i,e)},scrollContainer:this.$.items,scrollTarget:this.$.table,reorderElements:!0,__disableHeightPlaceholder:!0}),this._tooltipController=new M(this),this.addController(this._tooltipController),this._tooltipController.setManual(!0),this.__emptyStateContentObserver=new Y(this.$.emptystateslot,({currentNodes:i})=>{this.$.emptystatecell._content=i[0],this.__hasEmptyStateContent=!!this.$.emptystatecell._content})}updated(i){super.updated(i),i.has("__hostVisible")&&!i.get("__hostVisible")&&(this._resetKeyboardNavigation(),requestAnimationFrame(()=>this.__scrollToPendingIndexes())),(i.has("__headerRect")||i.has("__footerRect")||i.has("__itemsRect"))&&setTimeout(()=>this.__updateMinHeight()),i.has("__tableRect")&&(setTimeout(()=>this.__updateColumnsBodyContentHidden()),this.__updateHorizontalScrollPosition())}__getBodyCellCoordinates(i){if(this.$.items.contains(i)&&i.localName==="td")return{item:i.parentElement._item,column:i._column}}__focusBodyCell({item:i,column:e}){let t=this._getRenderedRows().find(s=>s._item===i);(t&&[...t.children].find(s=>s._column===e))?.focus()}_focusFirstVisibleRow(){let i=this.__getFirstVisibleItem();this.__rowFocusMode=!0,i.focus()}_flatSizeChanged(i,e,t,r){if(e&&t&&r){let s=this.shadowRoot.activeElement,n=this.__getBodyCellCoordinates(s),a=e.size||0;e.size=i,e.update(a-1,a-1),i<a&&e.update(i-1,i-1),n&&s.parentElement.hidden&&this.__focusBodyCell(n),this._resetKeyboardNavigation()}}__createVirtualizerElements(i){let e=[];for(let t=0;t<i;t++){let r=this.__createBodyRow();this._columnTree&&this.__renderBodyRow(r),e.push(r)}return this._columnTree?.at(-1).forEach(t=>{t.performUpdate?.()}),e}__onCellKeyDown(i){i.currentTarget._column?.__onCellKeyDown?.(i)}__onCellMouseEnter(i){!bt&&!ie&&!this.$.scroller.hasAttribute("scrolling")&&this._showTooltip(i)}__onCellMouseLeave(){!bt&&!ie&&this._hideTooltip()}__onCellMouseDown(){!bt&&!ie&&this._hideTooltip(!0)}__updateVirtualizerElement(i,e){this._preventScrollerRotatingCellFocus(i,e),this._columnTree&&(i.index=e,this.__ensureRowItem(i),this.__ensureRowHierarchy(i),this.__updateRow(i))}_columnTreeChanged(i){let e=i.at(-1);e.filter(t=>!this.#e.includes(t)).forEach(t=>{t._cells=[]}),this.#e=e,this._renderColumnTree(),this.__updateColumnsBodyContentHidden()}__computeEmptyState(i,e){return i===0&&e}_renderColumnTree(){this._debouncerHiddenChanged?.cancel(),this.__renderBodyDebouncer?.cancel(),ne(this.$.items,i=>{this.__updateRow(i)}),this.__renderHeaderFooter(),this.__renderSizer(),this._columnTree.at(-1).forEach(i=>{i._cells=[...i._cells??[]],i.performUpdate?.()}),this.__updateHorizontalScrollPosition(),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows(),this.__updateHeaderAndFooter()}__updateRow(i,{skipRenderers:e=!1}={}){let t=this.__getRowItem(i);if(t&&(i._item=t),this.__renderBodyRow(i),!t)return;let r=this.__getRowModel(i);this.__a11yUpdateRowSelected(i,r.selected),this._filterDragAndDrop(i,r),this.__updateDragSourceParts(i,r),e||ne(i,s=>{if(!(s._column&&!s._column.isConnected)&&s._renderer){let n=s._column||this;s._renderer.call(n,s._content,n,r)}}),this._updateDetailsCellHeight(i),this.__a11yUpdateRowExpanded(i,r.expanded)}__getRowModel(i){return{index:i.index,item:i._item,level:this.__getRowLevel(i),expanded:this._isExpanded(i._item),selected:this._isSelected(i._item),hasChildren:this._hasChildren(i._item),detailsOpened:!!this.rowDetailsRenderer&&this._isDetailsOpened(i._item)}}_showTooltip(i){if(this._tooltipController.node?.isConnected){let t=i.target;this._tooltipController.setTarget(t),this._tooltipController.setContext(this.getEventContext(i)),this._tooltipController.open({focus:i.type==="focusin",hover:i.type==="mouseenter"})}}_hideTooltip(i){this._tooltipController.close(i)}requestContentUpdate(){this.__updateHeaderAndFooter(),this.__updateVisibleRows()}__updateHeaderAndFooter(){(this._columnTree||[]).forEach(i=>{i.forEach(e=>{e._renderHeaderAndFooter&&e._renderHeaderAndFooter()})})}__updateVisibleRows(i,e){this.__virtualizer?.update(i,e)}__updateMinHeight(){let e=this.$.header.clientHeight,t=this.$.footer.clientHeight,r=this.$.table.offsetHeight-this.$.table.clientHeight,s=e+36+t+r;this.__minHeightStyleSheet||(this.__minHeightStyleSheet=new CSSStyleSheet,this.shadowRoot.adoptedStyleSheets.push(this.__minHeightStyleSheet)),this.__minHeightStyleSheet.replaceSync(`:host { --_grid-min-height: ${s}px; }`)}};var Md={selectAll:"Select All",selectAllUnavailable:"Select All unavailable",selectRow:"Select Row {rowHeader}",sorter:"Sort by {column}"},oo=class extends Bn(xe(E(w(g(y(m)))))){static get is(){return"vaadin-grid"}static get styles(){return[qs,it]}static get defaultI18n(){return Md}get i18n(){return super.i18n}set i18n(i){super.i18n=i}render(){return p`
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
          aria-label="${k(this.accessibleName)}"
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
    `}};_(oo);var Ue=class extends L{constructor(i){if(super(i),this.it=x,i.type!==q.CHILD)throw Error(this.constructor.directiveName+"() can only be used in child bindings")}render(i){if(i===x||i==null)return this._t=void 0,this.it=i;if(i===z)return i;if(typeof i!="string")throw Error(this.constructor.directiveName+"() called with a non-string value");if(i===this.it)return this._t;this.it=i;let e=[i];return e.raw=e,this._t={_$litType$:this.constructor.resultType,strings:e,values:[]}}};Ue.directiveName="unsafeHTML",Ue.resultType=1;var vb=P(Ue);var Dt=class extends Ue{};Dt.directiveName="unsafeSVG",Dt.resultType=2;var Nn=P(Dt);function so(o){let i=x;if(o){let e=o.cloneNode(!0);e.removeAttribute("id"),i=ti`${Nn(e.outerHTML)}`}return i}function $d(o){return He(o,Qs.SVG)||o===x}function Hn(o){let i=o==null||o===""?x:o;return $d(i)||(console.error("[vaadin-icon] Invalid svg passed, please use Lit svg literal."),i=x),i}var Ft={},Vn=new Set;function Ci(o,i){return(o||"").replace(`${i}:`,"")}function jn(o){return o?o.split(":")[0]||"vaadin":void 0}function zd(o,i,e){let r=(o.children.length===1&&o.firstElementChild.localName==="use"?o.firstElementChild:null)?.getAttribute("href");return r?.startsWith("#")?i[Ci(r.slice(1),e)]:null}function Un(o,i){let e=[...o.querySelectorAll("[id]")],t=e.reduce((s,n)=>{let a=Ci(n.id,i);return s[a]=n,s},{}),r={...t};e.forEach(s=>{let n=zd(s,r,i);n&&(t[Ci(s.id,i)]=n)}),o._icons=t}var Wn=o=>class extends o{static get observedAttributes(){return["name","size"]}static get attachedIcons(){return Vn}static getIconset(i){return Ft[i]}static getIconSvg(i,e){let t=e||jn(i),r=this.getIconset(t);if(!i||!r)return{svg:so(null)};let s=Ci(i,t),n=r._icons[s];return{preserveAspectRatio:n?n.getAttribute("preserveAspectRatio"):null,svg:so(n),size:r.size,viewBox:n?n.getAttribute("viewBox"):null}}static register(i,e,t){if(!Ft[i]){let r=document.createElement("vaadin-iconset");r.appendChild(t.content.cloneNode(!0)),Ft[i]=r,Un(r,i),r.size=e,r.name=i}}get name(){return this.__name}set name(i){let e=this.__name;this.__name=i,this.__nameChanged(i,e)}get size(){return this.__size??24}set size(i){this.__size=i}connectedCallback(){["name","size"].forEach(i=>{if(this.hasOwnProperty(i)){let e=this[i];delete this[i],this[i]=e}}),this.style.display="none"}attributeChangedCallback(i,e,t){i==="name"?this.name=t:i==="size"&&(this.size=t==null?null:Number(t))}__updateIcons(i){Vn.forEach(e=>{i===jn(e.icon)&&e._applyIcon()})}__nameChanged(i,e){e&&delete Ft[e],i&&(Ft[i]=this,Un(this,i),this.__updateIcons(i))}};var Bt=class extends Wn(HTMLElement){static get is(){return"vaadin-iconset"}};_(Bt);var qn=u`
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
`;var Si=new ResizeObserver(o=>{setTimeout(()=>{o.forEach(i=>{i.target.isConnected&&(i.target.resizables?i.target.resizables.forEach(e=>{e._onResize(i.contentRect)}):i.target._onResize(i.contentRect))})})}),Od=o=>class extends o{get _observeParent(){return!1}connectedCallback(){if(super.connectedCallback(),Si.observe(this),this._observeParent){let e=this.parentNode instanceof ShadowRoot?this.parentNode.host:this.parentNode;e.resizables||(e.resizables=new Set),e.resizables.size===0&&Si.observe(e),e.resizables.add(this),this.__parent=e}}disconnectedCallback(){super.disconnectedCallback(),Si.unobserve(this);let e=this.__parent;if(this._observeParent&&e){let t=e.resizables;t&&(t.delete(this),t.size===0&&Si.unobserve(e)),this.__parent=null}}_onResize(e){}},Te=$(Od);var Gn=P(class extends L{constructor(o){if(super(o),o.type!==q.CHILD)throw Error("templateContent can only be used in child bindings")}render(o){return this.vt===o?z:(this.vt=o,document.importNode(o.content,!0))}});var Rd="http://www.w3.org/2000/svg",Ld=new Set(["svg","g","defs","symbol","use","switch","title","desc","path","rect","circle","ellipse","line","polyline","polygon","text","tspan","textPath","linearGradient","radialGradient","stop","clipPath","mask","pattern","marker","filter","feBlend","feColorMatrix","feComponentTransfer","feComposite","feConvolveMatrix","feDiffuseLighting","feDisplacementMap","feDistantLight","feDropShadow","feFlood","feFuncA","feFuncB","feFuncG","feFuncR","feGaussianBlur","feMerge","feMergeNode","feMorphology","feOffset","fePointLight","feSpecularLighting","feSpotLight","feTile","feTurbulence","animate","animateTransform"]),Dd=new Set(["d","fill","opacity","r","stroke","stroke-dasharray","stroke-dashoffset","transform"]),Fd=/(?:url|src)\s*\((?!\s*['"]?#)|image-set|cross-fade|\bimage\s*\(|element\s*\(/iu;function Bd(o){return o.namespaceURI!==Rd||!Ld.has(o.localName)?!1:!o.localName.startsWith("animate")||Dd.has(o.getAttribute("attributeName"))}function Nd({name:o,value:i}){return o.startsWith("on")||o.includes(":")&&o!=="xlink:href"?!1:o==="href"||o==="xlink:href"?i.startsWith("#"):!i.includes("\\")&&!Fd.test(i)}function Hd(o){o.querySelectorAll("*").forEach(i=>{if(!Bd(i)){i.remove();return}[...i.attributes].forEach(e=>{Nd(e)||i.removeAttribute(e.name)})})}function Vd(){let o=document.createElement("style");o.textContent=`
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
    `;let i=document.createElement("div");i.classList.add("vaadin-icon-test-element");let e=document.createElement("div");e.attachShadow({mode:"open"}),e.shadowRoot.innerHTML="<slot></slot>",e.append(i.cloneNode()),document.body.append(o,i,e);let t=[...document.querySelectorAll(".vaadin-icon-test-element")].find(r=>getComputedStyle(r,"::before").height!=="2px");return o.remove(),i.remove(),e.remove(),!t}function Kn(){return CSS.supports("container-type: inline-size")?be?!Vd():!1:!0}function Yn(o){let i=document.createElement("template");i.innerHTML=o;let e=i.content.querySelector("svg");return e?(Hd(e),i.content.replaceChildren(...e.childNodes),{svg:ti`${Gn(i)}`,svgElement:e}):null}var jd=Kn(),Xn=o=>jd?class extends Te(o){static get styles(){return u`
            :host::after,
            :host::before {
              font-size: var(--vaadin-icon-visual-size, var(--_vaadin-font-icon-size));
            }
          `}updated(i){super.updated(i),(i.has("char")||i.has("iconClass")||i.has("ligature"))&&this.__updateFontIconSize()}_onResize(){this.__updateFontIconSize()}__updateFontIconSize(){if(this.char||this.iconClass||this.ligature){let{paddingTop:i,paddingBottom:e,height:t}=getComputedStyle(this),r=parseFloat(t)-parseFloat(i)-parseFloat(e);this.style.setProperty("--_vaadin-font-icon-size",`${r}px`)}}}:o;var no=new Map,ao=customElements.get("vaadin-iconset"),Zn=o=>class extends Xn(o){static get properties(){return{icon:{type:String,reflectToAttribute:!0,observer:"__iconChanged",sync:!0},svg:{type:Object,sync:!0},src:{type:String,sync:!0},symbol:{type:String,sync:!0},iconClass:{type:String,reflectToAttribute:!0,sync:!0},char:{type:String,sync:!0},ligature:{type:String,sync:!0},fontFamily:{type:String,observer:"__fontFamilyChanged",sync:!0},size:{type:Number,value:24,sync:!0},__preserveAspectRatio:String,__useRef:String,__viewBox:String,__fill:String,__stroke:String,__strokeWidth:String,__strokeLinecap:String,__strokeLinejoin:String}}static get observers(){return["__fontChanged(iconClass, char, ligature)","__srcChanged(src, symbol)"]}static get observedAttributes(){return[...super.observedAttributes,"class"]}constructor(){super(),this.__fetch=fetch.bind(window)}get __iconClasses(){return this.iconClass?this.iconClass.split(" "):[]}ready(){super.ready(),this._tooltipController=new M(this),this.addController(this._tooltipController)}connectedCallback(){super.connectedCallback(),ao.attachedIcons.add(this)}disconnectedCallback(){super.disconnectedCallback(),ao.attachedIcons.delete(this)}_applyIcon(){let{preserveAspectRatio:i,svg:e,size:t,viewBox:r}=ao.getIconSvg(this.icon);r&&(this.__viewBox=r),i&&(this.__preserveAspectRatio=i),t&&t!==this.size&&(this.size=t),this.svg=e}__iconChanged(i){i?this._applyIcon():this.svg=null}async __srcChanged(i,e){if(this.__useRef=void 0,!i){this.svg=null;return}if(this.icon="",!/^\s*data:/iu.test(i)&&(e||i.includes("#"))){let[t,r]=i.split("#");this.__useRef=`${t}#${e||r}`;return}try{no.has(i)||no.set(i,this.__fetch(i,{mode:"cors"}).then(s=>{if(!s.ok)throw new Error("Error loading icon");return s.text()}).then(s=>{let n=Yn(s);if(!n)throw new Error(`SVG element not found on path: ${i}`);return n}));let{svg:t,svgElement:r}=await no.get(i);if(i!==this.src||e!==this.symbol)return;this.svg=t,e&&(this.__useRef=`#${e}`),this.__viewBox=r.getAttribute("viewBox"),this.__fill=r.getAttribute("fill"),this.__stroke=r.getAttribute("stroke"),this.__strokeWidth=r.getAttribute("stroke-width"),this.__strokeLinecap=r.getAttribute("stroke-linecap"),this.__strokeLinejoin=r.getAttribute("stroke-linejoin")}catch(t){console.error(t),this.svg=null}}__fontChanged(i,e,t){this.classList.remove(...this.__addedIconClasses||[]),i&&(this.__addedIconClasses=[...this.__iconClasses],this.classList.add(...this.__addedIconClasses));let r=t;e&&(r=e.length>1?String.fromCodePoint(parseInt(e,16)):e),T(this,"font-icon-content",r),(i||e||t)&&!this.icon&&(this.icon="")}attributeChangedCallback(i,e,t){super.attributeChangedCallback(i,e,t),i==="class"&&this.hasUpdated&&this.__iconClasses.some(r=>!this.classList.contains(r))&&this.classList.add(...this.__iconClasses)}__fontFamilyChanged(i){this.style.fontFamily=`'${i}'`}};var lo=class extends Zn(E(w(g(y(m))))){static get is(){return"vaadin-icon"}static get styles(){return[qn,super.styles].filter(Boolean)}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return p`
      <span class="baseline"></span>
      <svg
        version="1.1"
        xmlns="http://www.w3.org/2000/svg"
        xmlns:xlink="http://www.w3.org/1999/xlink"
        viewBox="${this.__viewBox||`0 0 ${this.size} ${this.size}`}"
        preserveAspectRatio="${this.__preserveAspectRatio||"xMidYMid meet"}"
        fill="${k(this.__fill)}"
        stroke="${k(this.__stroke)}"
        stroke-width="${k(this.__strokeWidth)}"
        stroke-linecap="${k(this.__strokeLinecap)}"
        stroke-linejoin="${k(this.__strokeLinejoin)}"
        aria-hidden="true"
      >
        <g id="svg-group">${Hn(this.svg)}</g>
        <g id="use-group" visibility="${this.__useRef?"visible":"hidden"}">
          <use href="${k(this.__useRef)}" />
        </g>
      </svg>

      <slot name="tooltip"></slot>
    `}};_(lo);function Ud(o,i){return[...i.entries()].every(([e,t])=>o.getAll(e).includes(t))}function ho(o,i,e={matchNested:!1}){let t=document.baseURI,r=new URL(o,t),s=new URL(i,t),n=r.origin===s.origin,a=e.matchNested?r.pathname===s.pathname||r.pathname.startsWith(`${s.pathname}/`):r.pathname===s.pathname;return n&&a&&Ud(r.searchParams,s.searchParams)}var co={get pathname(){return document.location.pathname},get search(){return document.location.search}};var Ei=u`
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

  @media (forced-colors: active) {
    [part='toggle-button']::before {
      background: CanvasText;
    }
  }
`;var Wd=u`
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
`,Qn=[Ei,it,Wd];var qd={toggle:"Toggle child items"},uo=class extends O{constructor(i,e){super(i,e,null,{observe:!0,multiple:!0})}initAddedNode(){this.host.requestUpdate()}teardownNode(){this.host.requestUpdate()}},Ii=o=>class extends xe(o){static get properties(){return{_itemsCount:{type:Number,value:0}}}static get defaultI18n(){return qd}constructor(){super(),this._childrenController=new uo(this,this._itemsSlotName)}get i18n(){return super.i18n}set i18n(e){super.i18n=e}get _items(){return this._childrenController.nodes}get _itemsSlotName(){return"children"}firstUpdated(){super.firstUpdated(),this.addController(this._childrenController)}willUpdate(e){super.willUpdate(e),this._itemsCount=this._items.length}updated(e){super.updated(e),e.has("_itemsCount")&&this.toggleAttribute("has-children",this._itemsCount>0),(e.has("_itemsCount")||e.has("__effectiveI18n"))&&this._items.forEach(t=>{t.i18n=this.__effectiveI18n})}};var po=class o extends Ii(oe(E(w(g(y(m)))))){static get is(){return"vaadin-side-nav-item"}static get properties(){return{path:{type:String},pathAliases:{type:Array,value:()=>[]},expanded:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},matchNested:{type:Boolean,value:!1},current:{type:Boolean,value:!1,readOnly:!0,reflectToAttribute:!0},target:{type:String},routerIgnore:{type:Boolean,value:!1},__tooltipText:{type:String}}}static get styles(){return Qn}constructor(){super(),this.__boundUpdateCurrent=this.__updateCurrent.bind(this)}get _button(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","listitem")}updated(i){super.updated(i),(i.has("path")||i.has("pathAliases")||i.has("matchNested"))&&this.__updateCurrent(),(i.has("disabled")||i.has("_itemsCount"))&&this._items.forEach(e=>{e.disabled=this.disabled})}connectedCallback(){super.connectedCallback(),this.__updateCurrent(),window.addEventListener("popstate",this.__boundUpdateCurrent),window.addEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.addEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}disconnectedCallback(){super.disconnectedCallback(),window.removeEventListener("popstate",this.__boundUpdateCurrent),window.removeEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.removeEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}render(){return p`
      <div id="content" part="content" @click="${this._onContentClick}">
        <a
          id="link"
          ?disabled="${this.disabled}"
          tabindex="${this.disabled||this.path==null?"-1":"0"}"
          href="${k(this.disabled?null:this.path)}"
          target="${k(this.target)}"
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
    `}ready(){super.ready(),this._tooltipController=new M(this),this._tooltipController.setTarget(this.$.content),this._tooltipController.setAriaTarget(null),this._tooltipController.addEventListener("tooltip-changed",i=>{let{node:e}=i.detail;e?(this.__tooltipText=e.textContent.trim(),e.setAttribute("aria-hidden","true")):this.__tooltipText=""}),this.addController(this._tooltipController)}_onButtonClick(i){i.stopPropagation(),this.__toggleExpanded()}_onContentClick(i){this.path!=null&&!i.composedPath().find(e=>e===this.$.link)?this.$.link.click():this.path==null&&this.hasAttribute("has-children")&&!this.disabled&&this.__toggleExpanded()}__toggleExpanded(){this.expanded=!this.expanded}__updateCurrent(){this._setCurrent(this.__isCurrent()),this.current&&(this.__expandParentItems(),this.expanded=this._items.length>0)}__expandParentItems(){if(this.closest("vaadin-side-nav")?.noAutoExpand)return;let e=this.__getParentItem();e&&(e.__expandParentItems(),e.expanded=!0)}__getParentItem(){return this.parentElement instanceof o?this.parentElement:null}__isCurrent(){if(this.path==null)return!1;let i=`${co.pathname}${co.search}`,e={matchNested:this.matchNested};return ho(i,this.path,e)||this.pathAliases.some(t=>ho(i,t,e))}};_(po);var fo=new WeakMap;function Gd(o){return fo.has(o)||fo.set(o,new Set),fo.get(o)}function Kd(o,i){let e=document.createElement("style");e.textContent=o,i===document?document.head.appendChild(e):i.insertBefore(e,i.firstChild)}var Yd=o=>class extends o{get slotStyles(){return[]}connectedCallback(){super.connectedCallback(),this.__applySlotStyles()}__applySlotStyles(){let e=this.getRootNode(),t=Gd(e);this.slotStyles.forEach(r=>{t.has(r)||(Kd(r,e),t.add(r))})}},pt=$(Yd);var Xd=u`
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

  [part='label']:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  ::slotted([slot='label']) {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    margin: 0;
  }
`,Jn=[Ei,Xd],ea=u`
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
`;var mo=class extends Ii(pt(Q(E(w(g(y(m))))))){static get is(){return"vaadin-side-nav"}static get shadowRootOptions(){return{...m.shadowRootOptions,delegatesFocus:!0}}static get properties(){return{collapsible:{type:Boolean,value:!1,reflectToAttribute:!0},collapsed:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},onNavigate:{attribute:!1},location:{observer:"__locationChanged"},noAutoExpand:{type:Boolean,reflectToAttribute:!0,value:!1}}}static get styles(){return Jn}get slotStyles(){return[ea]}constructor(){super(),this._labelId=`side-nav-label-${W()}`,this.addEventListener("click",this.__onClick)}get _itemsSlotName(){return""}get focusElement(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","navigation")}render(){return p`
      ${this.collapsible?p`
              <button
                part="label"
                @click="${this._onLabelClick}"
                aria-expanded="${!this.collapsed}"
                aria-controls="children"
              >
                <slot name="label" @slotchange="${this._onLabelSlotChange}"></slot>
                <span part="toggle-button" aria-hidden="true"></span>
              </button>
            `:p`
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
    `}_shouldSetFocus(i){return i.composedPath()[0]===this.focusElement}_onLabelClick(){this.collapsible&&this.__toggleCollapsed()}_onLabelSlotChange(){let i=this.querySelector('[slot="label"]');i?(i.id||(i.id=this._labelId),this.setAttribute("aria-labelledby",i.id)):this.removeAttribute("aria-labelledby")}__locationChanged(){window.dispatchEvent(new CustomEvent("side-nav-location-changed"))}__toggleCollapsed(){this.collapsed=!this.collapsed}__onClick(i){if(!this.onNavigate||i.metaKey||i.shiftKey)return;let t=i.composedPath(),r=t.find(l=>l.localName&&l.localName.includes("side-nav-item")),s=t.find(l=>l instanceof HTMLAnchorElement);if(!r||!r.shadowRoot.contains(s)||!(s.href&&s.href.startsWith(location.origin))||r.target==="_blank"||r.routerIgnore)return;this.onNavigate({path:r.path,target:r.target,current:r.current,expanded:r.expanded,pathAliases:r.pathAliases,originalEvent:i})!==!1&&i.preventDefault()}};_(mo);var ta=u`
  :host {
    display: flex;
    align-items: center;
    min-height: var(--vaadin-input-field-height, auto);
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
`;var Nt=class extends w(N(g(y(m)))){static get is(){return"vaadin-input-container"}static get styles(){return ta}static get properties(){return{disabled:{type:Boolean,reflectToAttribute:!0},readonly:{type:Boolean,reflectToAttribute:!0},invalid:{type:Boolean,reflectToAttribute:!0}}}render(){return p`
      <slot name="prefix"></slot>
      <slot></slot>
      <slot name="suffix"></slot>
    `}ready(){super.ready(),this.addEventListener("pointerdown",i=>{i.target===this&&i.preventDefault()}),this.addEventListener("click",i=>{i.target===this&&this.shadowRoot.querySelector("slot:not([name])").assignedNodes({flatten:!0}).forEach(e=>e.focus&&e.focus())})}};_(Nt);var ia=u`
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
`;var ft=u`
  :host {
    --_helper-below-field: initial;
    --_helper-above-field: ;
    --_no-helper: initial;
    --_has-helper: ;
    --_no-error: initial;
    --_has-error: ;
    --_rows-after-input: ;
    --_gap: var(--vaadin-input-field-container-gap, var(--vaadin-gap-xs));
    --_gap-s: round(var(--_gap) / 3, 2px);
    /* Single-line input-field height, 1lh resolves on ::before */
    --_field-input-default-height: calc(
      1lh + var(--vaadin-padding-block-container) * 2 + var(--vaadin-input-field-border-width, 1px) * 2
    );
    /* Input-field height mirrored by the baseline guide */
    --_field-input-height: var(--_field-input-default-height);
    display: inline-grid;
    grid-template:
      '                           label' auto
      var(--_helper-above-field, 'helper' auto)
      '                           baseline' 0
      '                           input' 1fr
      var(--_rows-after-input)
      var(--_helper-below-field, 'helper' auto)
      '                           error' auto
      / 100%;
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
    --_baseline-height: var(--vaadin-field-baseline-input-height, var(--_field-input-height));
    content: '\\2003' / '';
    grid-column: baseline;
    grid-row: 1 / baseline;
    align-self: end;
    /* Center text like the input container */
    display: flex;
    align-items: center;
    box-sizing: border-box;
    height: var(--_baseline-height);
    font-size: var(--vaadin-input-field-value-font-size, inherit);
    line-height: var(--vaadin-input-field-value-line-height, inherit);
    padding: var(
      --vaadin-input-field-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    border: var(--vaadin-input-field-border-width, 1px) solid transparent;
    pointer-events: none;
    margin-bottom: calc(var(--_baseline-height) * -1);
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
`,ra=u`
  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) {
    --_label-aside-width: 0px;
    --_label-aside-gap: 0px;

    grid-template:
      var(--_helper-above-field, '.     helper' auto)
      '                           .     baseline' 0
      '                           label input' 1fr
      var(--_rows-after-input)
      var(--_helper-below-field, 'label helper' auto)
      '                           label error' auto
      / var(--_label-aside-width) minmax(0, 1fr);
    column-gap: var(--_label-aside-gap);
  }

  :host(:is([theme~='label-aside'][has-label], [data-form-layout-has-labels-aside])) {
    --_label-aside-width: var(--vaadin-input-field-label-aside-width, auto);
    --_label-aside-gap: var(--vaadin-input-field-label-aside-gap, 1em);
  }

  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='label'] {
    width: auto;
    min-width: auto;
    align-self: baseline;
    margin-bottom: 0;
    text-align: var(--vaadin-input-field-label-aside-text-align, inherit);
  }

  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='input-field'],
  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='group-field'],
  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='input-fields'] {
    align-self: baseline;
  }
`;ye({name:"--_field-input-custom-height",syntax:"<length>",inherits:!1,initialValue:"0px"});var oa=u`
  :host::before {
    --_field-input-custom-height: var(--vaadin-input-field-height, 0px);
    --_field-input-height: max(var(--_field-input-custom-height), var(--_field-input-default-height));
  }
`;var mt=[ft,ra,oa,ia];var Pe=class extends O{constructor(i,e,t={}){let{uniqueIdPrefix:r}=t;super(i,"input","input",{initializer:(s,n)=>{n.value&&(s.value=n.value),n.type&&s.setAttribute("type",n.type),s.id=this.defaultId,typeof e=="function"&&e(s)},useUniqueId:!0,uniqueIdPrefix:r})}};var Zd=o=>class extends o{static get properties(){return{inputElement:{type:Object,readOnly:!0,observer:"_inputElementChanged",sync:!0},type:{type:String,readOnly:!0},value:{type:String,value:"",observer:"_valueChanged",notify:!0,sync:!0}}}constructor(){super(),this._boundOnInput=this._onInput.bind(this),this._boundOnChange=this._onChange.bind(this)}get _hasValue(){return this.value!=null&&this.value!==""}get _inputElementValueProperty(){return"value"}get _inputElementValue(){return this.inputElement?this.inputElement[this._inputElementValueProperty]:void 0}set _inputElementValue(e){this.inputElement&&(this.inputElement[this._inputElementValueProperty]=e)}clear(){this.value="",this._inputElementValue=""}_addInputListeners(e){e.addEventListener("input",this._boundOnInput),e.addEventListener("change",this._boundOnChange)}_removeInputListeners(e){e.removeEventListener("input",this._boundOnInput),e.removeEventListener("change",this._boundOnChange)}_forwardInputValue(e){this.inputElement&&(this._inputElementValue=e??"")}_inputElementChanged(e,t){e?this._addInputListeners(e):t&&this._removeInputListeners(t)}_onInput(e){let t=e.composedPath()[0];this.__userInput=e.isTrusted,this.value=t.value,this.__userInput=!1}_onChange(e){}_toggleHasValue(e){this.toggleAttribute("has-value",e)}_valueChanged(e,t){this._toggleHasValue(this._hasValue),!(e===""&&t===void 0)&&(this.__userInput||this._forwardInputValue(e))}},Me=$(Zd);var sa=o=>class extends Me(se(o)){static get properties(){return{clearButtonVisible:{type:Boolean,reflectToAttribute:!0,value:!1}}}get clearElement(){return console.warn(`Please implement the 'clearElement' property in <${this.localName}>`),null}ready(){super.ready(),this.clearElement&&(this.clearElement.addEventListener("mousedown",e=>this._onClearButtonMouseDown(e)),this.clearElement.addEventListener("click",e=>this._onClearButtonClick(e)))}_onClearButtonClick(e){e.preventDefault(),this._onClearAction()}_onClearButtonMouseDown(e){this._shouldKeepFocusOnClearMousedown()&&e.preventDefault(),de||this.inputElement.focus()}_onEscape(e){super._onEscape(e),this.clearButtonVisible&&this.value&&!this.readonly&&(e.stopPropagation(),this._onClearAction())}_onClearAction(){this._inputElementValue="",this.inputElement.dispatchEvent(new Event("input",{bubbles:!0,composed:!0})),this.inputElement.dispatchEvent(new Event("change",{bubbles:!0}))}_shouldKeepFocusOnClearMousedown(){return Z(this.inputElement)}};var Ai=class{#e;#t=!1;#i;#r;#s;#o;#a;#n=[];#d=[];constructor(i){this.host=i}setTarget(i){this.#e=i,this.#h(),this.#l(),this.#c(),this.#u()}setRequired(i){this.#t=i,this.#u()}setLabel(i){this.#i=i,this.#h()}setLabelledBy(i){this.#r=i,this.#l()}setDescribedBy(i){this.#s=i,this.#c()}setErrorId(i){this.#o=i,this.#c()}setHelperId(i){this.#a=i,this.#c()}#h(){this.#e&&T(this.#e,"aria-label",this.#i)}#l(){this.#e&&(Or(this.#e,"aria-labelledby",this.#n),this.#n=[this.#r],zr(this.#e,"aria-labelledby",this.#n))}#c(){this.#e&&(Or(this.#e,"aria-describedby",this.#d),this.#d=[this.#s,this.#a,this.#o],zr(this.#e,"aria-describedby",this.#d))}#u(){this.#e&&(["input","textarea"].includes(this.#e.localName)||T(this.#e,"aria-required",this.#t))}};var re=document.createElement("div");re.style.position="fixed";re.style.clip="rect(0px, 0px, 0px, 0px)";re.setAttribute("aria-live","polite");document.body.appendChild(re);var ki;function _t(o,i={}){let e=i.mode||"polite",t=i.timeout??150;e==="alert"?(re.removeAttribute("aria-live"),re.removeAttribute("role"),ki=S.debounce(ki,G,()=>{re.setAttribute("role","alert")})):(ki&&ki.cancel(),re.removeAttribute("role"),re.setAttribute("aria-live",e)),re.textContent="",setTimeout(()=>{re.textContent=o},t)}var Ti=class extends ee{constructor(i){super(i,"error-message","div")}setErrorMessage(i){this.errorMessage=i,this.updateDefaultNode(this.node)}setInvalid(i){this.invalid=i,this.updateDefaultNode(this.node)}initAddedNode(i){i!==this.defaultNode&&this.initCustomNode(i)}initNode(i){this.updateDefaultNode(i)}initCustomNode(i){i.textContent&&!this.errorMessage&&(this.errorMessage=i.textContent.trim()),super.initCustomNode(i)}restoreDefaultNode(){this.attachDefaultNode()}updateDefaultNode(i){let{errorMessage:e,invalid:t}=this,r=!!(t&&e&&e.trim()!=="");i&&(i.textContent=r?e:"",i.hidden=!r,r&&_t(e,{mode:"assertive"})),super.updateDefaultNode(i)}};var Pi=class extends ee{constructor(i){super(i,"helper",null)}setHelperText(i){this.helperText=i,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{helperText:i}=this;if(i&&i.trim()!==""){this.tagName="div";let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(i){i&&(i.textContent=this.helperText),super.updateDefaultNode(i)}initCustomNode(i){super.initCustomNode(i),this.observeNode(i)}};var Mi=class extends ee{constructor(i){super(i,"label","label")}setLabel(i){this.label=i,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{label:i}=this;if(i&&i.trim()!==""){let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(i){i&&(i.textContent=this.label),super.updateDefaultNode(i)}initCustomNode(i){super.initCustomNode(i),this.observeNode(i)}};var na=o=>class extends o{static get properties(){return{label:{type:String,observer:"_labelChanged"}}}constructor(){super(),this._labelController=new Mi(this),this._labelController.addEventListener("slot-content-changed",e=>{this.toggleAttribute("has-label",e.detail.hasContent)})}get _labelId(){return this._labelNode?.id}get _labelNode(){return this._labelController.node}ready(){super.ready(),this.addController(this._labelController)}_labelChanged(e){this._labelController.setLabel(e)}};var Qd=o=>class extends o{static get properties(){return{invalid:{type:Boolean,reflectToAttribute:!0,notify:!0,value:!1,sync:!0},manualValidation:{type:Boolean,value:!1},required:{type:Boolean,reflectToAttribute:!0,sync:!0}}}validate(){let i=this.checkValidity();return this._setInvalid(!i),this.dispatchEvent(new CustomEvent("validated",{detail:{valid:i}})),i}checkValidity(){return!this.required||!!this.value}_setInvalid(i){this._shouldSetInvalid(i)&&(this.invalid=i)}_shouldSetInvalid(i){return!0}_requestValidation(){this.manualValidation||this.validate()}},$i=$(Qd);var zi=o=>class extends $i(na(o)){static get properties(){return{ariaTarget:{type:Object},errorMessage:{type:String},helperText:{type:String},accessibleName:{type:String},accessibleNameRef:{type:String},accessibleDescriptionRef:{type:String}}}constructor(){super(),this._labelController.addEventListener("slot-content-changed",e=>{this.#e(e)}),this._helperController=new Pi(this),this._helperController.addEventListener("slot-content-changed",e=>{this.#t(e)}),this._errorController=new Ti(this),this._errorController.addEventListener("slot-content-changed",e=>{this.#i(e)}),this._fieldAriaController=new Ai(this)}get _errorNode(){return this._errorController.node}get _helperNode(){return this._helperController.node}ready(){super.ready(),this.addController(this._fieldAriaController),this.addController(this._helperController),this.addController(this._errorController)}updated(e){super.updated(e),e.has("invalid")&&this._errorController.setInvalid(this.invalid),e.has("errorMessage")&&this._errorController.setErrorMessage(this.errorMessage),e.has("helperText")&&this._helperController.setHelperText(this.helperText),e.has("ariaTarget")&&this._fieldAriaController.setTarget(this.ariaTarget),e.has("required")&&this._fieldAriaController.setRequired(this.required),e.has("accessibleName")&&this.__updateFieldAriaControllerLabel(),(e.has("accessibleName")||e.has("accessibleNameRef"))&&this.__updateFieldAriaControllerLabelledBy(),e.has("accessibleDescriptionRef")&&this.__updateFieldAriaControllerDescribedBy()}__updateFieldAriaControllerLabel(){this._fieldAriaController.setLabel(this.accessibleName)}__updateFieldAriaControllerLabelledBy(){let e=null;this.accessibleNameRef?e=this.accessibleNameRef:this.hasAttribute("has-label")&&!this.accessibleName&&(e=this._labelNode?.id),this._fieldAriaController.setLabelledBy(e)}__updateFieldAriaControllerDescribedBy(){this._fieldAriaController.setDescribedBy(this.accessibleDescriptionRef)}#e(e){this.__updateFieldAriaControllerLabelledBy()}#t(e){let{hasContent:t}=e.detail;this.toggleAttribute("has-helper",t),t?this._fieldAriaController.setHelperId(this._helperNode?.id):this._fieldAriaController.setHelperId(null)}#i(e){this.toggleAttribute("has-error-message",e.detail.hasContent),setTimeout(()=>{this.invalid?this._fieldAriaController.setErrorId(this._errorNode?.id):this._fieldAriaController.setErrorId(null)})}};var Jd=o=>class extends Ce($i(Me(o))){static get constraints(){return["required"]}static get delegateAttrs(){return[...super.delegateAttrs,"required"]}ready(){super.ready(),this._createConstraintsObserver()}checkValidity(){return this.inputElement&&this._hasValidConstraints(this.constructor.constraints.map(e=>this[e]))?this.inputElement.checkValidity():!this.invalid}_hasValidConstraints(e){return e.some(t=>this.__isValidConstraint(t))}_createConstraintsObserver(){this._createMethodObserver(`_constraintsChanged(stateTarget, ${this.constructor.constraints.join(", ")})`)}_constraintsChanged(e,...t){if(!e)return;let r=this._hasValidConstraints(t),s=this.__previousHasConstraints&&!r;(this._hasValue||this.invalid)&&r?this._requestValidation():s&&!this.manualValidation&&this._setInvalid(!1),this.__previousHasConstraints=r}_onChange(e){e.stopPropagation(),this._requestValidation(),this.dispatchEvent(new CustomEvent("change",{detail:{sourceEvent:e},bubbles:e.bubbles,cancelable:e.cancelable}))}__isValidConstraint(e){return!!e||e===0}},aa=$(Jd);var Oi=o=>class extends pt(rt(aa(zi(sa(se(o)))))){static get properties(){return{allowedCharPattern:{type:String,observer:"_allowedCharPatternChanged"},autoselect:{type:Boolean,value:!1},name:{type:String,reflectToAttribute:!0},placeholder:{type:String,reflectToAttribute:!0},readonly:{type:Boolean,value:!1,reflectToAttribute:!0},title:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"name","type","placeholder","readonly","invalid","title"]}constructor(){super(),this._boundOnPaste=this._onPaste.bind(this),this._boundOnDrop=this._onDrop.bind(this),this._boundOnBeforeInput=this._onBeforeInput.bind(this)}get slotStyles(){let e=this.localName;return[`
          /* Needed for Safari, where ::slotted(...)::placeholder does not work */
          ${e} > :is(input[slot='input'], textarea[slot='textarea'])::placeholder {
            font: inherit;
            color: inherit;
          }

          /* Override built-in autofill styles */
          ${e} > input[slot='input']:autofill {
            -webkit-text-fill-color: var(--vaadin-input-field-autofill-color, black) !important;
            background-clip: text !important;
          }

          ${e}:has(> input[slot='input']:autofill)::part(input-field) {
            --vaadin-input-field-background: var(--vaadin-input-field-autofill-background, lightyellow) !important;
            --vaadin-input-field-value-color: var(--vaadin-input-field-autofill-color, black) !important;
            --vaadin-input-field-button-text-color: var(--vaadin-input-field-autofill-color, black) !important;
          }
        `]}_onFocus(e){super._onFocus(e),this.autoselect&&this.inputElement&&this.inputElement.select()}_addInputListeners(e){super._addInputListeners(e),e.addEventListener("paste",this._boundOnPaste),e.addEventListener("drop",this._boundOnDrop),e.addEventListener("beforeinput",this._boundOnBeforeInput)}_removeInputListeners(e){super._removeInputListeners(e),e.removeEventListener("paste",this._boundOnPaste),e.removeEventListener("drop",this._boundOnDrop),e.removeEventListener("beforeinput",this._boundOnBeforeInput)}_onKeyDown(e){super._onKeyDown(e),this.allowedCharPattern&&!this.__shouldAcceptKey(e)&&e.target===this.inputElement&&(e.preventDefault(),this._markInputPrevented())}_markInputPrevented(){this.setAttribute("input-prevented",""),this._preventInputDebouncer=S.debounce(this._preventInputDebouncer,B.after(200),()=>{this.removeAttribute("input-prevented")})}_shouldAcceptText(e){return this.__allowedTextRegExp.test(e)}__shouldAcceptKey(e){return e.metaKey||e.ctrlKey||!e.key||e.key.length!==1||this.__allowedCharRegExp.test(e.key)}_onPaste(e){if(this.allowedCharPattern){let t=e.clipboardData.getData("text");this._shouldAcceptText(t)||(e.preventDefault(),this._markInputPrevented())}}_onDrop(e){if(this.allowedCharPattern){let t=e.dataTransfer.getData("text");this._shouldAcceptText(t)||(e.preventDefault(),this._markInputPrevented())}}_onBeforeInput(e){this.allowedCharPattern&&e.data&&!this._shouldAcceptText(e.data)&&(e.preventDefault(),this._markInputPrevented())}_allowedCharPatternChanged(e){if(e)try{this.__allowedCharRegExp=new RegExp(`^${e}$`,"u"),this.__allowedTextRegExp=new RegExp(`^${e}*$`,"u")}catch(t){console.error(t)}}};var Ri=o=>class extends Oi(o){static get properties(){return{autocomplete:{type:String},autocorrect:{type:String,reflectToAttribute:!0},autocapitalize:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"autocapitalize","autocomplete","autocorrect"]}_inputElementChanged(e,t){super._inputElementChanged(e,t),e&&(e.value&&e.value!==this.value&&(console.warn(`Please define value on the <${this.localName}> component!`),e.value=""),this.value&&(e.value=this.value))}_setFocused(e){super._setFocused(e),!e&&document.hasFocus()&&this._requestValidation()}_onInput(e){super._onInput(e),this.invalid&&this._requestValidation()}_valueChanged(e,t){super._valueChanged(e,t),t!==void 0&&this.invalid&&this._requestValidation()}};var ae=class{constructor(i,e){this.input=i,e.addEventListener("slot-content-changed",t=>{this.#e(t.detail.node)}),this.#e(e.node)}#e(i){i&&(i.addEventListener("click",this.#t),this.input&&i.setAttribute("for",this.input.id))}#t=()=>{let i=e=>{e.stopImmediatePropagation(),this.input.removeEventListener("click",i)};this.input.addEventListener("click",i)}};var la=o=>class extends Ri(o){static get properties(){return{maxlength:{type:Number},minlength:{type:Number},pattern:{type:String},inputMode:{type:String,attribute:"inputmode"}}}static get delegateAttrs(){return[...super.delegateAttrs,"maxlength","minlength","pattern","inputMode"]}static get constraints(){return[...super.constraints,"maxlength","minlength","pattern"]}constructor(){super(),this._setType("text")}get clearElement(){return this.$.clearButton}ready(){super.ready(),this.addController(new Pe(this,e=>{this._setInputElement(e),this._setFocusElement(e),this.stateTarget=e,this.ariaTarget=e})),this.addController(new ae(this.inputElement,this._labelController))}};var _o=class extends la(w(E(g(y(m))))){static get is(){return"vaadin-text-field"}static get styles(){return[mt]}render(){return p`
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
          theme="${k(this._theme)}"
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
    `}ready(){super.ready(),this._tooltipController=new M(this),this._tooltipController.setPosition("top"),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}_renderSuffix(){return p`
      <slot name="suffix" slot="suffix"></slot>
      <div id="clearButton" part="field-button clear-button" slot="suffix" aria-hidden="true"></div>
    `}};_(_o);var Li=(o,i=o)=>u`
  :host {
    position: relative;
    isolation: isolate;
    align-items: baseline;
    column-gap: var(--vaadin-${v(i)}-gap, var(--vaadin-gap-s));
    grid-template: none;
    grid-template-columns: auto 1fr;
    grid-template-rows: repeat(auto-fill, minmax(0, max-content));
    -webkit-tap-highlight-color: transparent;
    --_cursor: var(--vaadin-clickable-cursor);
    --_marker-color: var(--vaadin-${v(i)}-marker-color, var(--vaadin-${v(i)}-background, var(--vaadin-background-color)));
    --_marker-filter: var(--vaadin-${v(i)}-marker-color, saturate(0) invert(1) hue-rotate(180deg) contrast(100) brightness(100));
  }

  :host(:not([has-label], [has-helper], [has-error-message])) {
    column-gap: 0;
  }

  :host([data-form-layout-has-labels-aside]) {
    padding-inline-start: calc(var(--vaadin-form-layout-label-width) + var(--vaadin-form-layout-label-spacing));
  }

  [part='${v(o)}'],
  [part='label'],
  ::slotted(label) {
    grid-row: 1;
  }

  [part='label'],
  ::slotted(label) {
    font-size: var(--vaadin-${v(i)}-label-font-size, var(--vaadin-input-field-label-font-size, inherit));
    line-height: var(--vaadin-${v(i)}-label-line-height, var(--vaadin-input-field-label-line-height, inherit));
    font-weight: var(--vaadin-${v(i)}-label-font-weight, var(--vaadin-input-field-label-font-weight, 500));
    color: var(--vaadin-${v(i)}-label-color, var(--vaadin-input-field-label-color, var(--vaadin-text-color)));
    word-break: break-word;
    cursor: var(--_cursor);
  }

  [part='${v(o)}'] {
    grid-column: 1;
  }

  [part='label'],
  [part='helper-text'],
  [part='error-message'] {
    margin-bottom: 0;
    grid-column: 2;
    width: auto;
    min-width: auto;
  }

  [part='helper-text'],
  [part='error-message'] {
    margin-top: var(--_gap-s);
  }

  [part='helper-text'] {
    grid-row: 2;
  }

  [part='error-message'] {
    grid-row: 3;
  }

  /* Baseline vertical alignment */
  :host::before {
    grid-row: 1;
    grid-column: 1;
    margin: 0;
    padding: 0;
    border: 0;
    height: auto;
  }

  /* visually hidden */
  ::slotted(input) {
    appearance: none;
    cursor: var(--_cursor);
    position: absolute;
    grid-row: 1 / 2;
    grid-column: 1 / 2;
    /* Ensure minimum click target (WCAG) */
    inset-block: min(0px, (100% - 24px) / 2);
    inset-inline: min(0px, (100% - 24px) / 2);
    /* Override 16px from iOS UA stylesheet and CSS resets */
    width: auto !important;
    height: auto !important;
    margin: 0 !important;
  }

  /* Cover the gap next to the label */
  :host([has-label]) ::slotted(input) {
    inset-inline-end: calc(min(0px, (100% - 24px) / 2) - var(--vaadin-${v(i)}-gap, var(--vaadin-gap-s)));
  }

  /* Make the space next to the label clickable */
  [part~='label'] {
    position: static;
    justify-self: start;
  }

  :host([has-label]) ::slotted(label)::after {
    content: '';
    position: absolute;
    grid-row: 1 / 2;
    grid-column: 2 / 3;
    inset: 0;
    z-index: -1;
  }

  /* Cover the full host height when there is nothing below the label */
  :host(:not([has-helper], [has-error-message])) ::slotted(input),
  :host(:not([has-helper], [has-error-message])) ::slotted(label)::after {
    grid-row: auto;
  }

  /* Control container (checkbox, radio button) */
  [part='${v(o)}'] {
    background: var(--vaadin-${v(i)}-background, var(--vaadin-background-color));
    border-color: var(--vaadin-${v(i)}-border-color, var(--vaadin-input-field-border-color, var(--vaadin-border-color)));
    border-radius: var(--vaadin-${v(i)}-border-radius, var(--vaadin-radius-s));
    border-style: var(--_border-style, solid);
    --_border-width: var(--vaadin-${v(i)}-border-width, var(--vaadin-input-field-border-width, 1px));
    border-width: var(--_border-width);
    box-sizing: border-box;
    color: var(--_marker-color);
    height: var(--vaadin-${v(i)}-size, round(1.125em, 2px));
    width: var(--vaadin-${v(i)}-size, round(1.125em, 2px));
    position: relative;
    cursor: var(--_cursor);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  :host(:is([checked], [indeterminate])) {
    --vaadin-${v(i)}-background: var(--vaadin-text-color);
    --vaadin-${v(i)}-border-color: transparent;
  }

  :host([readonly]) {
    --vaadin-${v(o)}-background: transparent;
    --vaadin-${v(o)}-border-color: var(--vaadin-border-color);
    --vaadin-${v(o)}-marker-color: var(--vaadin-text-color);
    --_border-style: dashed;
    --_cursor: var(--vaadin-disabled-cursor);

    [part='label'],
    ::slotted(label) {
      cursor: default;
    }
  }

  :host([disabled]) {
    --vaadin-${v(i)}-background: var(--vaadin-input-field-disabled-background, var(--vaadin-background-container-strong));
    --vaadin-${v(i)}-border-color: transparent;
    --vaadin-${v(i)}-marker-color: var(--vaadin-text-color-disabled);
    --_cursor: var(--vaadin-disabled-cursor);
  }

  /* Focus ring */
  :host([focus-ring]) [part='${v(o)}'] {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--_border-width) * -1);
  }

  :host([focus-ring]:is([checked], [indeterminate])) [part='${v(o)}'] {
    outline-offset: 1px;
  }

  :host([readonly][focus-ring]) [part='${v(o)}'] {
    --vaadin-${v(i)}-border-color: transparent;
    outline-offset: calc(var(--_border-width) * -1);
    outline-style: dashed;
  }

  /* Checked indicator (checkmark, dot) */
  [part='${v(o)}']::after {
    content: '\\2003' / '';
    background: currentColor;
    border-radius: inherit;
    display: flex;
    align-items: center;
    filter: var(--_marker-filter);
  }

  :host(:not([checked], [indeterminate])) [part='${v(o)}']::after {
    opacity: 0;
  }

  /* Reverse variant */
  :host([theme~='reverse']) {
    grid-template-columns: 1fr auto;

    &::before {
      display: none;
    }

    [part='label'],
    [part='helper-text'],
    [part='error-message'] {
      grid-column: 1;
    }

    [part='${v(o)}'] {
      grid-column: 2;
    }

    ::slotted(input) {
      grid-column: 2 / 3;
    }

    ::slotted(label)::after {
      grid-column: 1 / 2;
    }
  }

  :host([theme~='reverse'][has-label]) ::slotted(input) {
    inset-inline: calc(min(0px, (100% - 24px) / 2) - var(--vaadin-${v(i)}-gap, var(--vaadin-gap-s))) min(0px, (100% - 24px) / 2);
  }

  :host(:not([has-label])) ::slotted(input) {
    grid-column: 1 / -1;
  }

  @media (forced-colors: active) {
    :host(:is([checked], [indeterminate])) {
      --vaadin-${v(i)}-border-color: CanvasText !important;
    }

    :host(:is([checked], [indeterminate])) [part='${v(o)}'] {
      background: SelectedItem !important;
    }

    :host(:is([checked], [indeterminate])) [part='${v(o)}']::after {
      background: SelectedItemText !important;
    }

    :host([readonly]) [part='${v(o)}']::after {
      background: CanvasText !important;
    }

    :host([disabled]) {
      --vaadin-${v(i)}-border-color: GrayText !important;
    }

    :host([disabled]) [part='${v(o)}']::after {
      background: GrayText !important;
    }
  }
`;var eh=u`
  [part='checkbox'] {
    color: var(--vaadin-checkbox-checkmark-color, var(--_marker-color));
  }

  [part='checkbox']::after {
    inset: 0;
    mask: var(--_vaadin-icon-checkmark) 50% /
      var(--vaadin-checkbox-checkmark-size, var(--vaadin-checkbox-marker-size, 100%)) no-repeat;
    filter: var(--vaadin-checkbox-checkmark-color, var(--_marker-filter));
  }

  :host([indeterminate]) [part='checkbox']::after {
    mask-image: var(--_vaadin-icon-minus);
  }
`,da=[ft,Li("checkbox"),eh];var ha=o=>class extends Ce(oe(Me(o))){static get properties(){return{checked:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0,sync:!0}}}static get delegateProps(){return[...super.delegateProps,"checked"]}_onChange(e){let t=e.target;this._toggleChecked(t.checked)}_toggleChecked(e){this.checked=e}};var Di=o=>class extends pt(zi(ha(rt(Je(o))))){static get properties(){return{name:{type:String,value:""},readonly:{type:Boolean,value:!1,reflectToAttribute:!0}}}static get observers(){return["__readonlyChanged(readonly, inputElement)"]}static get delegateAttrs(){return[...super.delegateAttrs,"name","invalid","required"]}constructor(){super(),this._setType("checkbox"),this._boundOnInputClick=this._onInputClick.bind(this),this.value="on",this.tabindex=0}get slotStyles(){return[`
          ${this.localName} > input[slot='input'] {
            opacity: 0;
          }
        `]}ready(){super.ready(),this.addController(new Pe(this,e=>{this._setInputElement(e),this._setFocusElement(e),this.stateTarget=e,this.ariaTarget=e})),this.addController(new ae(this.inputElement,this._labelController)),this._createPropertyObserver("checked","_checkedChanged")}updated(e){super.updated(e),e.has("required")&&this.required===!1&&this._requestValidation()}_shouldSetActive(e){let[t]=e.composedPath(),r=t===this.inputElement||t.part.contains("required-indicator")||this._labelNode?.contains(t)&&!t.closest("a");return this.readonly||!r?!1:super._shouldSetActive(e)}_addInputListeners(e){super._addInputListeners(e),e.addEventListener("click",this._boundOnInputClick)}_removeInputListeners(e){super._removeInputListeners(e),e.removeEventListener("click",this._boundOnInputClick)}_onInputClick(e){this.readonly&&e.preventDefault()}__readonlyChanged(e,t){t&&T(t,"aria-readonly",e)}checkValidity(){return!this.required||!!this.checked}_setFocused(e){super._setFocused(e),!e&&document.hasFocus()&&this._requestValidation()}_checkedChanged(e,t){(e||t)&&this._requestValidation()}_onRequiredIndicatorClick(){this._labelNode?.click()}};var go=class extends Di(E(w(g(y(m))))){static get is(){return"vaadin-checkbox"}static get styles(){return da}static get properties(){return{indeterminate:{type:Boolean,notify:!0,value:!1,reflectToAttribute:!0}}}static get delegateProps(){return[...super.delegateProps,"indeterminate"]}render(){return p`
      <div class="vaadin-checkbox-container">
        <div part="checkbox" aria-hidden="true"></div>
        <slot name="input"></slot>
        <div part="label">
          <slot name="label"></slot>
          <div part="required-indicator" @click="${this._onRequiredIndicatorClick}"></div>
        </div>
        <div part="helper-text">
          <slot name="helper"></slot>
        </div>
        <div part="error-message">
          <slot name="error-message"></slot>
        </div>
      </div>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this._tooltipController=new M(this),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}_toggleChecked(i){this.indeterminate&&(this.indeterminate=!1),super._toggleChecked(i)}};_(go);var th=new WeakSet;function ca(o){th.add(o)}var Fi=class{saveFocus(i){this.focusNode=i||It()}restoreFocus(i){let e=this.focusNode;if(!e)return;let t={preventScroll:i?i.preventScroll:!1,focusVisible:i?i.focusVisible:!1};It()===document.body?setTimeout(()=>e.focus(t)):e.focus(t),this.focusNode=null}};var ua=o=>class extends o{static get properties(){return{focusTrap:{type:Boolean,value:!1},autofocus:{type:Boolean,value:!1},restoreFocusOnClose:{type:Boolean,value:!1},restoreFocusNode:{type:HTMLElement}}}static get manageFocus(){return!0}constructor(){super(),this.__manageFocus=this.constructor.manageFocus,this.__manageFocus&&(this.__focusTrapController=new Xe(this),this.__focusRestorationController=new Fi)}get _contentRoot(){return this}ready(){super.ready(),this.__manageFocus&&(this.addController(this.__focusTrapController),this.addController(this.__focusRestorationController))}get _focusRoot(){return this.$.overlay}_resetFocus(){if(this.__manageFocus&&(this.focusTrap&&this.__focusTrapController.releaseFocus(),this.restoreFocusOnClose&&this._shouldRestoreFocus())){let e=K(),t=!e;this.__focusRestorationController.restoreFocus({preventScroll:t,focusVisible:e})}}_saveFocus(){this.__manageFocus&&this.restoreFocusOnClose&&this.__focusRestorationController.saveFocus(this.restoreFocusNode)}_initFocus(){if(!this.__manageFocus||fe(this._focusRoot))return;let e=hi(this._focusRoot);e.some(Z)||(e.find(r=>this.#e(r))??(this.autofocus?e[0]:null))?.focus({focusVisible:K()}),this.focusTrap&&this.__focusTrapController.trapFocus(this._focusRoot)}_shouldRestoreFocus(){let e=It();return e===document.body||this._deepContains(e)}_deepContains(e){if(this._contentRoot.contains(e))return!0;let t=e,r=e.ownerDocument;for(;t&&t!==r&&t!==this._contentRoot;)t=t.assignedSlot||t.parentNode||t.host;return t===this._contentRoot}#e(e){let t=this._focusRoot,r=e;for(;r&&r!==t&&r!==this;){if(r.autofocus&&(r===e||customElements.get(r.localName)))return!0;r=r.assignedSlot||r.parentNode||r.host}return!1}};var Bi=new Set,Ni=()=>[...Bi].filter(o=>!o.hasAttribute("closing")),ih=o=>{let i=Ni(),e=i.indexOf(o);return e===-1?[]:i.slice(e+1)},rh=(o,i)=>o._deepContains(i),pa=(o,i=e=>!0)=>{let e=Ni().filter(i);return o===e.pop()},fa=o=>class extends o{get _last(){return pa(this)}get _isAttached(){return Bi.has(this)}bringToFront(){if(pa(this))return;let e=ih(this),t=e.filter(r=>r._hasOverlayPositionMixin&&rh(this,r));t.length!==e.length&&[this,...t].forEach(r=>{r.matches(":popover-open")&&(r.hidePopover(),r.showPopover()),r._removeAttachedInstance(),r._appendAttachedInstance()})}_enterModalState(){document.body.style.pointerEvents!=="none"&&(this._previousDocumentPointerEvents=document.body.style.pointerEvents,document.body.style.pointerEvents="none"),Ni().forEach(e=>{e!==this&&e.toggleAttribute("suppressed",!0)})}_exitModalState(){this._previousDocumentPointerEvents!==void 0&&(document.body.style.pointerEvents=this._previousDocumentPointerEvents,delete this._previousDocumentPointerEvents);let e=Ni(),t;for(;(t=e.pop())&&!(t!==this&&(t.toggleAttribute("suppressed",!1),!t.modeless)););}_appendAttachedInstance(){Bi.add(this)}_removeAttachedInstance(){this._isAttached&&Bi.delete(this)}};function ma(o,i){let e=null,t,r=document.documentElement;function s(){t&&clearTimeout(t),e?.disconnect(),e=null}function n(a=!1,l=1){s();let{left:d,top:c,width:h,height:f}=o.getBoundingClientRect();if(a||i(),!h||!f)return;let b=Math.floor(c),C=Math.floor(r.clientWidth-(d+h)),I=Math.floor(r.clientHeight-(c+f)),V=Math.floor(d),A={rootMargin:`${-b}px ${-C}px ${-I}px ${-V}px`,threshold:Math.max(0,Math.min(1,l))||1},j=!0;function gt(le){let vt=le[0].intersectionRatio;if(vt!==l){if(!j)return n();vt?n(!1,vt):t=setTimeout(()=>{n(!1,1e-7)},1e3)}j=!1}e=new IntersectionObserver(gt,A),e.observe(o)}return n(!0),s}function _a(o){return o.getAnimations().filter(i=>i instanceof CSSAnimation&&i.effect.getComputedTiming().activeDuration>0)}function H(o,i,e){let t=[o];o.owner&&t.push(o.owner),typeof e=="string"?t.forEach(r=>{r.setAttribute(i,e)}):e?t.forEach(r=>{r.setAttribute(i,"")}):t.forEach(r=>{r.removeAttribute(i)})}var Hi=o=>class extends ua(fa(o)){static get properties(){return{opened:{type:Boolean,notify:!0,observer:"_openedChanged",reflectToAttribute:!0,sync:!0},owner:{type:Object,sync:!0},model:{type:Object,sync:!0},renderer:{type:Object,sync:!0},modeless:{type:Boolean,value:!1,reflectToAttribute:!0,observer:"_modelessChanged",sync:!0},hidden:{type:Boolean,reflectToAttribute:!0,observer:"_hiddenChanged",sync:!0},withBackdrop:{type:Boolean,value:!1,reflectToAttribute:!0,observer:"_withBackdropChanged",sync:!0}}}static get observers(){return["_rendererOrDataChanged(renderer, owner, model, opened)"]}get _rendererRoot(){return this}constructor(){super(),this._boundMouseDownListener=this._mouseDownListener.bind(this),this._boundMouseUpListener=this._mouseUpListener.bind(this),this._boundOutsideClickListener=this._outsideClickListener.bind(this),this._boundKeydownListener=this._keydownListener.bind(this),ie&&(this._boundIosResizeListener=()=>this._detectIosNavbar())}firstUpdated(){super.firstUpdated(),this.popover="manual",this.addEventListener("click",()=>{}),this.$.backdrop&&this.$.backdrop.addEventListener("click",()=>{})}connectedCallback(){super.connectedCallback(),this._boundIosResizeListener&&(this._detectIosNavbar(),window.addEventListener("resize",this._boundIosResizeListener)),this.opened&&this._attachOverlay()}disconnectedCallback(){super.disconnectedCallback(),this.__scheduledOpen&&(cancelAnimationFrame(this.__scheduledOpen),this.__scheduledOpen=null),this._boundIosResizeListener&&window.removeEventListener("resize",this._boundIosResizeListener)}requestContentUpdate(){this.renderer&&this.renderer.call(this.owner,this._rendererRoot,this.owner,this.model)}close(e){let t=new CustomEvent("vaadin-overlay-close",{bubbles:!0,cancelable:!0,detail:{overlay:this,sourceEvent:e}});this.dispatchEvent(t),document.body.dispatchEvent(t),t.defaultPrevented||(this.opened=!1)}setBounds(e,t=!0){let r=this.$.overlay,s={...e};t&&r.style.position!=="absolute"&&(r.style.position="absolute"),Object.keys(s).forEach(n=>{s[n]!==null&&!isNaN(s[n])&&(s[n]=`${s[n]}px`)}),Object.assign(r.style,s)}_detectIosNavbar(){if(!this.opened)return;let e=window.innerHeight,r=window.innerWidth>e,s=document.documentElement.clientHeight;r&&s>e?this.style.setProperty("--vaadin-overlay-viewport-bottom",`${s-e}px`):this.style.setProperty("--vaadin-overlay-viewport-bottom","0px")}_shouldAddGlobalListeners(){return!this.modeless}_addGlobalListeners(){this.__hasGlobalListeners||(this.__hasGlobalListeners=!0,document.addEventListener("mousedown",this._boundMouseDownListener),document.addEventListener("mouseup",this._boundMouseUpListener),document.documentElement.addEventListener("click",this._boundOutsideClickListener,!0))}_removeGlobalListeners(){this.__hasGlobalListeners&&(this.__hasGlobalListeners=!1,document.removeEventListener("mousedown",this._boundMouseDownListener),document.removeEventListener("mouseup",this._boundMouseUpListener),document.documentElement.removeEventListener("click",this._boundOutsideClickListener,!0))}_rendererOrDataChanged(e,t,r,s){let n=this._oldOwner!==t||this._oldModel!==r;this._oldModel=r,this._oldOwner=t;let a=this._oldRenderer!==e,l=this._oldRenderer!==void 0;this._oldRenderer=e;let d=this._oldOpened!==s;this._oldOpened=s,a&&l&&(this._rendererRoot.innerHTML="",delete this._rendererRoot._$litPart$),s&&e&&(a||d||n)&&this.requestContentUpdate()}_modelessChanged(e){this.opened&&(this._shouldAddGlobalListeners()?this._addGlobalListeners():this._removeGlobalListeners()),e?this._exitModalState():this.opened&&this._enterModalState(),H(this,"modeless",e)}_withBackdropChanged(e){H(this,"with-backdrop",e)}_openedChanged(e,t){if(e){if(!this.isConnected){this.opened=!1;return}this._saveFocus(),this._animatedOpening(),this.__scheduledOpen=requestAnimationFrame(()=>{setTimeout(()=>{this._initFocus();let r=new CustomEvent("vaadin-overlay-open",{detail:{overlay:this},bubbles:!0});this.dispatchEvent(r),document.body.dispatchEvent(r)})}),document.addEventListener("keydown",this._boundKeydownListener),this._shouldAddGlobalListeners()&&this._addGlobalListeners()}else t&&(this.__scheduledOpen&&(cancelAnimationFrame(this.__scheduledOpen),this.__scheduledOpen=null),this._resetFocus(),this._animatedClosing(),document.removeEventListener("keydown",this._boundKeydownListener),this._shouldAddGlobalListeners()&&this._removeGlobalListeners())}_hiddenChanged(e){e&&this.hasAttribute("closing")&&this._flushAnimation("closing")}_enqueueAnimation(e,t){let r=_a(this);if(r.length===0){t();return}let s=`__${e}Handler`,n=()=>{this[s]===n&&(delete this[s],t())};this[s]=n,Promise.all(r.map(a=>a.finished)).then(n,n)}_flushAnimation(e){let t=`__${e}Handler`;typeof this[t]=="function"&&this[t]()}_animatedOpening(){this._isAttached&&this.hasAttribute("closing")&&this._flushAnimation("closing"),this._attachOverlay(),this._appendAttachedInstance(),this.modeless||this._enterModalState(),H(this,"opening",!0),this._enqueueAnimation("opening",()=>{this._finishOpening()})}_attachOverlay(){this.matches(":popover-open")||this.showPopover()}_finishOpening(){H(this,"opening",!1)}_finishClosing(){this._detachOverlay(),this._removeAttachedInstance(),this.toggleAttribute("suppressed",!1),H(this,"closing",!1),this.dispatchEvent(new CustomEvent("vaadin-overlay-closed"))}_animatedClosing(){this.hasAttribute("opening")&&this._flushAnimation("opening"),this._isAttached&&(this._exitModalState(),H(this,"closing",!0),this.dispatchEvent(new CustomEvent("vaadin-overlay-closing")),this._enqueueAnimation("closing",()=>{this._finishClosing()}))}_detachOverlay(){this.hidePopover()}_mouseDownListener(e){this._mouseDownInside=e.composedPath().indexOf(this.$.overlay)>=0}_mouseUpListener(e){this._mouseUpInside=e.composedPath().indexOf(this.$.overlay)>=0}_shouldCloseOnOutsideClick(e){return this._last}_outsideClickListener(e){if(e.composedPath().includes(this.$.overlay)||this._mouseDownInside||this._mouseUpInside){this._mouseDownInside=!1,this._mouseUpInside=!1;return}if(!this._shouldCloseOnOutsideClick(e))return;let t=new CustomEvent("vaadin-overlay-outside-click",{cancelable:!0,detail:{sourceEvent:e}});this.dispatchEvent(t),this.opened&&!t.defaultPrevented&&(this.close(e),!this.opened&&!this.modeless&&ca(e))}_keydownListener(e){if(!(!this._last||e.defaultPrevented)&&!(!this._shouldAddGlobalListeners()&&!e.composedPath().includes(this._focusRoot))&&e.key==="Escape"){let t=new CustomEvent("vaadin-overlay-escape-press",{cancelable:!0,detail:{sourceEvent:e}});this.dispatchEvent(t),this.opened&&!t.defaultPrevented&&this.close(e)}}};var ga=[{name:"--vaadin-overlay-animation-duration",syntax:"<time>",initialValue:"0s"},{name:"--vaadin-overlay-animation-delay",syntax:"<time>",initialValue:"0s"},{name:"--vaadin-overlay-animation-timing-function",syntax:"*",initialValue:"ease"},{name:"--vaadin-overlay-opacity-closed",syntax:"<number>",initialValue:"0"},{name:"--vaadin-overlay-translate-closed",syntax:"<length>+ | <percentage>+",initialValue:"0px"},{name:"--vaadin-overlay-scale-closed",syntax:"<number> | <percentage>",initialValue:"1"},{name:"--vaadin-overlay-transform-closed",syntax:"*"}];ga.forEach(o=>{ye({inherits:!1,...o})});var oh=v(ga.map(({name:o})=>`${o}: inherit;`).join(`
`)),Vi=u`
  :host,
  [part='overlay'],
  [part='backdrop'] {
    ${oh}
  }

  :host(:where([opening], [closing])) {
    /* This empty animation only reports the state, the parts run the visible animation */
    animation-name: --no-op;
    animation-duration: var(--vaadin-overlay-animation-duration);
    animation-delay: var(--vaadin-overlay-animation-delay);
  }

  :host(:where([closing])) [part='overlay'],
  :host(:where([closing])) ::slotted(*) {
    pointer-events: none !important;
  }

  :host(:where([opening], [closing])) :is([part='overlay'], [part='backdrop']) {
    animation-name: --fade, --transform;
    animation-duration: var(--vaadin-overlay-animation-duration);
    animation-timing-function: var(--vaadin-overlay-animation-timing-function);
    animation-delay: var(--vaadin-overlay-animation-delay);
    /* Fill backwards only, so the closed value applies during the delay without overriding theme styles */
    animation-fill-mode: backwards;

    @media (prefers-reduced-motion) {
      animation-name: --fade;
    }
  }

  :host(:where([opening], [closing])) [part='backdrop'] {
    animation-name: --fade;
    animation-timing-function: linear;
    --vaadin-overlay-opacity-closed: 0;
  }

  :host(:where([closing])) :is([part='overlay'], [part='backdrop']) {
    animation-direction: reverse;
    animation-fill-mode: both;
  }

  @keyframes --no-op {
  }

  /* Only the closed state is declared, so the animations end at the value the part already has */
  @keyframes --transform {
    0% {
      transform: var(--vaadin-overlay-transform-closed);
      translate: var(--vaadin-overlay-translate-closed);
      scale: var(--vaadin-overlay-scale-closed);
    }
  }

  @keyframes --fade {
    0% {
      opacity: var(--vaadin-overlay-opacity-closed);
    }
  }
`;var sh=u`
  :host {
    z-index: 200;
    position: fixed;

    /* Despite of what the names say, <vaadin-overlay> is just a container
          for position/sizing/alignment. The actual overlay is the overlay part. */

    /* Default position constraints. Themes can
          override this to adjust the gap between the overlay and the viewport. */
    inset: max(env(safe-area-inset-top, 0px), var(--vaadin-overlay-viewport-inset, 8px))
      max(env(safe-area-inset-right, 0px), var(--vaadin-overlay-viewport-inset, 8px))
      max(env(safe-area-inset-bottom, 0px), var(--vaadin-overlay-viewport-bottom))
      max(env(safe-area-inset-left, 0px), var(--vaadin-overlay-viewport-inset, 8px));

    /* Override native [popover] user agent styles */
    width: auto;
    height: auto;
    border: none;
    padding: 0;
    background-color: transparent;
    overflow: visible;

    /* Use flexbox alignment for the overlay part. */
    display: flex;
    flex-direction: column; /* makes dropdowns sizing easier */
    /* Align to center by default. */
    align-items: center;
    justify-content: center;

    /* Allow centering when max-width/max-height applies. */
    margin: auto;

    /* The host is not clickable, only the overlay part is. */
    pointer-events: none;

    /* Remove tap highlight on touch devices. */
    -webkit-tap-highlight-color: transparent;

    /* CSS API for host */
    --vaadin-overlay-viewport-bottom: 8px;
  }

  :host([hidden]),
  :host(:not([opened]):not([closing])),
  :host(:not([opened]):not([closing])) [part='overlay'] {
    display: none !important;
  }

  :host([suppressed]) [part='overlay'],
  :host([suppressed]) ::slotted(*) {
    pointer-events: none !important;
  }

  [part='overlay'] {
    color: var(--vaadin-overlay-text-color, var(--vaadin-text-color));
    background: var(--vaadin-overlay-background, var(--vaadin-background-color));
    border: var(--vaadin-overlay-border-width, 1px) solid
      var(--vaadin-overlay-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--vaadin-overlay-border-radius, var(--vaadin-radius-m));
    box-shadow: var(--vaadin-overlay-shadow, 0 8px 24px -4px rgba(0, 0, 0, 0.3));
    box-sizing: border-box;
    max-width: 100%;
    overflow: auto;
    overscroll-behavior: contain;
    pointer-events: auto;
    -webkit-tap-highlight-color: initial;

    /* CSS reset for font styles */
    font: initial;
    letter-spacing: initial;
    text-align: initial;
    text-decoration: initial;
    text-indent: initial;
    text-transform: initial;
    user-select: text;
    white-space: initial;
    word-spacing: initial;

    /* Inherit font-family */
    font-family: inherit;
  }

  [part='backdrop'] {
    background: var(--vaadin-overlay-backdrop-background, rgba(0, 0, 0, 0.2));
    content: '';
    inset: 0;
    pointer-events: auto;
    position: fixed;
    z-index: -1;
  }

  [part='overlay']:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  @media (forced-colors: active) {
    [part='overlay'] {
      border: 3px solid !important;
    }
  }
`,Ht=[sh,Vi];var va=u`
  /* Optical centering */
  :host::before,
  :host::after {
    content: '';
    flex-basis: 0;
    flex-grow: 1;
  }

  :host::after {
    flex-grow: 1.1;
  }

  :host {
    cursor: default;
    --_overflow-indicator-height: var(--vaadin-dialog-overflow-indicator-height, 1px);
    --_overflow-indicator-color: var(--vaadin-dialog-overflow-indicator-color, var(--vaadin-border-color-secondary));
    --_focus-ring-space: calc(var(--vaadin-focus-ring-width, 2px) + 2px);
  }

  [part='overlay']:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  [part='overlay'] {
    color: var(--vaadin-dialog-text-color, var(--vaadin-overlay-text-color, var(--vaadin-text-color)));
    background: var(--vaadin-dialog-background, var(--vaadin-overlay-background, var(--vaadin-background-color)));
    background-origin: border-box;
    border: var(--vaadin-dialog-border-width, var(--vaadin-overlay-border-width, 1px)) solid
      var(--vaadin-dialog-border-color, var(--vaadin-overlay-border-color, var(--vaadin-border-color-secondary)));
    box-shadow: var(--vaadin-dialog-shadow, var(--vaadin-overlay-shadow, 0 8px 24px -4px rgba(0, 0, 0, 0.3)));
    border-radius: var(--vaadin-dialog-border-radius, var(--vaadin-radius-l));
    width: max-content;
    min-width: min(var(--vaadin-dialog-min-width, 4em), 100%);
    max-width: min(var(--vaadin-dialog-max-width, 100%), 100%);
    max-height: 100%;
  }

  [part='header'],
  [part='header-content'],
  [part='footer'] {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    flex: none;
    pointer-events: none;
    z-index: 1;
    gap: var(--vaadin-dialog-toolbar-gap, var(--vaadin-gap-s));
  }

  ::slotted(*) {
    pointer-events: auto;
  }

  [part='header'],
  [part='content'],
  [part='footer'] {
    padding: var(--vaadin-dialog-padding, var(--vaadin-padding-l));
  }

  :host([theme~='no-padding']) [part='content'] {
    padding: 0 !important;
  }

  /* Keep focus outlines inside the scrollable content's clipping area. */
  :host(:is([has-header], [has-title])) [part='content'] {
    padding-top: var(--_focus-ring-space);
  }

  :host([has-footer]) [part='content'] {
    padding-bottom: var(--_focus-ring-space);
  }

  [part='header'] {
    flex-wrap: nowrap;
  }

  ::slotted(div[slot='header-content']),
  ::slotted(div[slot='footer']),
  ::slotted(vaadin-dialog-content[slot]),
  ::slotted([slot='title']) {
    display: contents;
  }

  ::slotted([slot='title']) {
    font: inherit !important;
    color: inherit !important;
    overflow-wrap: anywhere;
  }

  [part='title'] {
    color: var(--vaadin-dialog-title-color, var(--vaadin-text-color));
    font-weight: var(--vaadin-dialog-title-font-weight, 600);
    font-size: var(--vaadin-dialog-title-font-size, 1em);
    line-height: var(--vaadin-dialog-title-line-height, inherit);
  }

  [part='header-content'] {
    flex: 1;
  }

  :host([has-title]) [part='header-content'],
  [part='footer'] {
    justify-content: flex-end;
  }

  :host(:not([has-title]):not([has-header])) [part='header'],
  :host(:not([has-header])) [part='header-content'],
  :host(:not([has-title])) [part='title'],
  :host(:not([has-footer])) [part='footer'] {
    display: none !important;
  }

  [part='header'],
  [part='footer'] {
    position: relative;

    &::after {
      content: '';
      opacity: 0;
      position: absolute;
      pointer-events: none;
      height: var(--_overflow-indicator-height);
      top: 100%;
      inset-inline: 0;
      background: linear-gradient(
        var(--_overflow-indicator-dir, to bottom),
        var(--_overflow-indicator-color),
        var(--_overflow-indicator-color) 1px,
        transparent
      );
    }
  }

  [part='footer']::after {
    top: auto;
    bottom: 100%;
    --_overflow-indicator-dir: to top;
  }

  :host([overflow~='top']) [part='header']::after,
  :host([overflow~='bottom']) [part='footer']::after {
    opacity: 1;
  }
`,k0=u`
  [part='overlay'] {
    position: relative;
    overflow: visible;
    display: flex;
  }

  :host([has-bounds-set]) [part='overlay'] {
    min-width: 0;
  }

  :host([has-bounds-set]:not([keep-in-viewport])) [part='overlay'] {
    max-width: none;
    max-height: none;
  }

  /* Content part scrolls by default */
  [part='content'] {
    flex: 1;
    min-height: 0;
    overflow: auto;
    overscroll-behavior: contain;
    clip-path: border-box;
  }

  [part='header'],
  :host(:not([has-title], [has-header])) [part='content'] {
    border-top-left-radius: inherit;
    border-top-right-radius: inherit;
  }

  [part='footer'],
  :host(:not([has-footer])) [part='content'] {
    border-bottom-left-radius: inherit;
    border-bottom-right-radius: inherit;
  }

  .resizer-container {
    display: flex;
    flex-direction: column;
    flex-grow: 1;
    max-width: 100%;
    border-radius: calc(
      var(--vaadin-dialog-border-radius, var(--vaadin-radius-l)) - var(
          --vaadin-dialog-border-width,
          var(--vaadin-overlay-border-width, 1px)
        )
    );
  }

  :host(:not([resizable])) .resizer {
    display: none;
  }

  .resizer {
    position: absolute;
    height: 16px;
    width: 16px;
  }

  .resizer.edge {
    height: 8px;
    width: 8px;
    inset: -4px;
  }

  .resizer.edge.n {
    width: auto;
    bottom: auto;
    cursor: ns-resize;
  }

  .resizer.ne {
    top: -4px;
    right: -4px;
    cursor: nesw-resize;
  }

  .resizer.edge.e {
    height: auto;
    left: auto;
    cursor: ew-resize;
  }

  .resizer.se {
    bottom: -4px;
    right: -4px;
    cursor: nwse-resize;
  }

  .resizer.edge.s {
    width: auto;
    top: auto;
    cursor: ns-resize;
  }

  .resizer.sw {
    bottom: -4px;
    left: -4px;
    cursor: nesw-resize;
  }

  .resizer.edge.w {
    height: auto;
    right: auto;
    cursor: ew-resize;
  }

  .resizer.nw {
    top: -4px;
    left: -4px;
    cursor: nwse-resize;
  }
`;var nh=u`
  :host {
    --vaadin-dialog-min-width: var(--vaadin-confirm-dialog-min-width, 15em);
    --vaadin-dialog-max-width: var(--vaadin-confirm-dialog-max-width, 25em);
  }

  ::slotted([slot='header']) {
    display: contents;
    font: inherit !important;
    color: inherit !important;
  }

  [part='header'] {
    color: var(--vaadin-dialog-title-color, var(--vaadin-text-color));
    font-weight: var(--vaadin-dialog-title-font-weight, 600);
    font-size: var(--vaadin-dialog-title-font-size, 1em);
    line-height: var(--vaadin-dialog-title-line-height, inherit);
  }

  [part='overlay'] {
    display: flex;
    flex-direction: column;
  }

  [part='content'] {
    flex: 1;
  }
`,ba=[Ht,va,nh];var vo=class extends Hi(N(w(g(y(m))))){static get is(){return"vaadin-confirm-dialog-overlay"}static get styles(){return ba}static get properties(){return{cancelButtonVisible:{type:Boolean,value:!1},rejectButtonVisible:{type:Boolean,value:!1}}}render(){return p`
      <div part="backdrop" id="backdrop" ?hidden="${!this.withBackdrop}"></div>
      <div part="overlay" id="overlay">
        <header part="header" role="presentation"><slot name="header"></slot></header>
        <div part="content" id="content">
          <div part="message"><slot></slot></div>
        </div>
        <div part="footer" role="toolbar">
          <div part="cancel-button" ?hidden="${!this.cancelButtonVisible}">
            <slot name="cancel-button"></slot>
          </div>
          <div part="reject-button" ?hidden="${!this.rejectButtonVisible}">
            <slot name="reject-button"></slot>
          </div>
          <div part="confirm-button">
            <slot name="confirm-button"></slot>
          </div>
        </div>
      </div>
    `}ready(){super.ready(),this.setAttribute("has-header",""),this.setAttribute("has-footer","")}get _contentRoot(){return this.owner}get _focusRoot(){return this.owner}};_(vo);var ya=o=>class extends o{static get properties(){return{width:{type:String},height:{type:String}}}static get observers(){return["__sizeChanged(width, height)"]}__sizeChanged(e,t){requestAnimationFrame(()=>this.$.overlay.setBounds({width:e,height:t},!1))}};var xa=o=>class extends ya(o){static get properties(){return{accessibleDescriptionRef:{type:String},opened:{type:Boolean,reflectToAttribute:!0,value:!1,notify:!0,sync:!0},header:{type:String,value:""},headingLevel:{type:Number},message:{type:String,value:""},confirmText:{type:String,value:"Confirm"},confirmTheme:{type:String,value:"primary"},noCloseOnEsc:{type:Boolean,value:!1},rejectButtonVisible:{type:Boolean,reflectToAttribute:!0,value:!1},rejectText:{type:String,value:"Reject"},rejectTheme:{type:String,value:"error tertiary"},cancelButtonVisible:{type:Boolean,reflectToAttribute:!0,value:!1},cancelText:{type:String,value:"Cancel"},cancelTheme:{type:String,value:"tertiary"},_cancelButton:{type:Object},_confirmButton:{type:Object},_headerNode:{type:Object},_messageNodes:{type:Array,value:()=>[]},_rejectButton:{type:Object}}}static get observers(){return["__updateConfirmButton(_confirmButton, confirmText, confirmTheme)","__updateCancelButton(_cancelButton, cancelText, cancelTheme, cancelButtonVisible)","__updateHeaderNode(_headerNode, header, headingLevel)","__updateMessageNodes(_messageNodes, message)","__updateRejectButton(_rejectButton, rejectText, rejectTheme, rejectButtonVisible)","__accessibleDescriptionRefChanged(_messageNodes, accessibleDescriptionRef)"]}constructor(){super(),this.__cancel=this.__cancel.bind(this),this.__confirm=this.__confirm.bind(this),this.__reject=this.__reject.bind(this)}connectedCallback(){super.connectedCallback(),this.__restoreOpened&&(this.opened=!0)}disconnectedCallback(){super.disconnectedCallback(),setTimeout(()=>{this.isConnected||(this.__restoreOpened=this.opened,this.opened=!1)})}ready(){super.ready(),this.role="alertdialog",this.setAttribute("aria-modal","true"),this.setAttribute("tabindex","0"),this._headerController=new O(this,"header","h3",{initializer:e=>{this._headerNode=e}}),this.addController(this._headerController),this._messageController=new O(this,"","div",{multiple:!0,observe:!1,initializer:e=>{this._messageNodes=[...this._messageNodes,e]}}),this.addController(this._messageController),this._cancelController=new O(this,"cancel-button","vaadin-button",{initializer:e=>{this.__setupSlottedButton("cancel",e)}}),this.addController(this._cancelController),this._rejectController=new O(this,"reject-button","vaadin-button",{initializer:e=>{this.__setupSlottedButton("reject",e)}}),this.addController(this._rejectController),this._confirmController=new O(this,"confirm-button","vaadin-button",{initializer:e=>{this.__setupSlottedButton("confirm",e)}}),this.addController(this._confirmController),this._overlayElement=this.$.overlay}updated(e){super.updated(e),e.has("header")&&(this.ariaLabel=this.header||"confirmation")}__onDialogOpened(){this._confirmButton&&this._confirmButton.focus()}__onDialogClosed(){this.dispatchEvent(new CustomEvent("closed"))}__accessibleDescriptionRefChanged(e,t){if(e)if(t)this.removeAttribute("aria-description"),this.setAttribute("aria-describedby",t);else{this.removeAttribute("aria-describedby");let r=e.map(s=>s.textContent.trim()).join(" ");this.setAttribute("aria-description",r)}}__setupSlottedButton(e,t){let r=`_${e}Button`,s=`__${e}`;this[r]&&this[r]!==t&&this[r].remove(),t.addEventListener("click",this[s]),this[r]=t}__updateCancelButton(e,t,r,s){e&&(e===this._cancelController.defaultNode&&(e.textContent=t,e.setAttribute("theme",r)),e.toggleAttribute("hidden",!s))}__updateConfirmButton(e,t,r){e&&e===this._confirmController.defaultNode&&(e.textContent=t,e.setAttribute("theme",r))}__updateHeaderNode(e,t,r){e&&e===this._headerController.defaultNode&&(e.textContent=t,e.setAttribute("aria-level",r??1))}__updateMessageNodes(e,t){if(e?.length>0){let r=e.find(s=>s===this._messageController.defaultNode);r&&(r.textContent=t)}}__updateRejectButton(e,t,r,s){e&&(e===this._rejectController.defaultNode&&(e.textContent=t,e.setAttribute("theme",r)),e.toggleAttribute("hidden",!s))}_onOverlayEscapePress(e){this.noCloseOnEsc?e.preventDefault():this.__cancel()}_onOverlayOutsideClick(e){e.preventDefault()}__confirm(){this.dispatchEvent(new CustomEvent("confirm")),this.opened=!1}__cancel(){this.dispatchEvent(new CustomEvent("cancel")),this.opened=!1}__reject(){this.dispatchEvent(new CustomEvent("reject")),this.opened=!1}};var bo=class extends xa(E(Ke(g(m)))){static get is(){return"vaadin-confirm-dialog"}static get styles(){return u`
      :host([opened]),
      :host([opening]),
      :host([closing]) {
        display: block !important;
        position: fixed;
        outline: none;
      }

      :host,
      :host([hidden]) {
        display: none !important;
      }

      :host(:focus-visible) ::part(overlay) {
        outline: var(--_focus-ring-width, var(--vaadin-focus-ring-width)) solid
          var(--_focus-ring-color, var(--vaadin-focus-ring-color));
      }
    `}render(){return p`
      <vaadin-confirm-dialog-overlay
        id="overlay"
        .owner="${this}"
        .opened="${this.opened}"
        theme="${k(this._theme)}"
        .cancelButtonVisible="${this.cancelButtonVisible}"
        .rejectButtonVisible="${this.rejectButtonVisible}"
        with-backdrop
        restore-focus-on-close
        focus-trap
        exportparts="backdrop, overlay, header, content, message, footer, cancel-button, confirm-button, reject-button"
        @opened-changed="${this._onOpenedChanged}"
        @vaadin-overlay-open="${this.__onDialogOpened}"
        @vaadin-overlay-closed="${this.__onDialogClosed}"
        @vaadin-overlay-outside-click="${this._onOverlayOutsideClick}"
        @vaadin-overlay-escape-press="${this._onOverlayEscapePress}"
      >
        <slot name="header" slot="header"></slot>
        <slot></slot>
        <slot name="cancel-button" slot="cancel-button"></slot>
        <slot name="reject-button" slot="reject-button"></slot>
        <slot name="confirm-button" slot="confirm-button"></slot>
      </vaadin-confirm-dialog-overlay>
    `}_onOpenedChanged(i){this.opened=i.detail.value}};_(bo);var wa=u`
  :host {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    white-space: nowrap;
    box-sizing: border-box;
    gap: var(--vaadin-chip-gap, 0);
    background: var(--vaadin-chip-background, var(--vaadin-background-container));
    color: var(--vaadin-chip-text-color, var(--vaadin-text-color));
    font-size: max(11px, var(--vaadin-chip-font-size, 0.875em));
    font-weight: var(--vaadin-chip-font-weight, 500);
    line-height: var(--vaadin-input-field-value-line-height, inherit);
    padding: 0 var(--vaadin-chip-padding, 0.3em);
    height: var(--vaadin-chip-height, calc(1lh / 0.875));
    border-radius: var(--vaadin-chip-border-radius, var(--vaadin-radius-m));
    border: var(--vaadin-chip-border-width, 1px) solid
      var(--vaadin-chip-border-color, var(--vaadin-border-color-secondary));
    cursor: default;
  }

  :host(:not([slot='overflow'])) {
    min-width: min(max-content, var(--vaadin-multi-select-combo-box-chip-min-width, 48px));
  }

  :host([focused]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-chip-border-width, 1px) * -1);
  }

  [part='label'] {
    overflow: hidden;
    text-overflow: ellipsis;
    margin-block: calc(var(--vaadin-chip-border-width, 1px) * -1);
  }

  [part='remove-button'] {
    flex: none;
    display: block;
    margin-inline-start: auto;
    margin-block: calc(var(--vaadin-chip-border-width, 1px) * -1);
    color: var(--vaadin-chip-remove-button-text-color, var(--vaadin-text-color-secondary));
    cursor: var(--vaadin-clickable-cursor);
    translate: 25%;
  }

  :host(:dir(rtl)) [part='remove-button'] {
    translate: -25%;
  }

  [part='remove-button']::before {
    content: '';
    display: block;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    background: currentColor;
    mask-image: var(--_vaadin-icon-cross);
  }

  :host([disabled]) {
    --vaadin-chip-text-color: var(--vaadin-text-color-disabled);
    cursor: var(--vaadin-disabled-cursor);
  }

  :host([hidden]),
  :host(:is([readonly], [disabled], [slot='overflow'])) [part='remove-button'] {
    display: none !important;
  }

  :host([slot='overflow']) {
    position: relative;
    margin-inline-start: 8px;
    min-width: 1.5em;
  }

  :host([slot='overflow'])::before,
  :host([slot='overflow'])::after {
    content: '';
    position: absolute;
    inset: calc(var(--vaadin-chip-border-width, 1px) * -1);
    border-inline-start: 2px solid var(--vaadin-chip-border-color, var(--vaadin-border-color-secondary));
    border-radius: inherit;
  }

  :host([slot='overflow'])::before {
    inset-inline-start: calc(-4px - var(--vaadin-chip-border-width, 1px));
  }

  :host([slot='overflow'])::after {
    inset-inline-start: calc(-8px - var(--vaadin-chip-border-width, 1px));
  }

  :host([count='2']) {
    margin-inline-start: 4px;
  }

  :host([count='1']) {
    margin-inline-start: 0;
  }

  :host([count='2'])::after,
  :host([count='1'])::before,
  :host([count='1'])::after {
    display: none;
  }

  @media (forced-colors: active) {
    :host {
      border: 1px solid !important;
    }

    [part='remove-button']::before {
      background: CanvasText;
    }
  }
`;var yo=class extends w(g(y(m))){static get is(){return"vaadin-multi-select-combo-box-chip"}static get styles(){return wa}static get properties(){return{disabled:{type:Boolean,reflectToAttribute:!0,sync:!0},readonly:{type:Boolean,reflectToAttribute:!0,sync:!0},label:{type:String,sync:!0},item:{type:Object}}}render(){return p`
      <div part="label">${this.label}</div>
      <div part="remove-button" @click="${this._onRemoveClick}"></div>
    `}_onRemoveClick(i){i.stopPropagation(),this.dispatchEvent(new CustomEvent("item-removed",{detail:{item:this.item},bubbles:!0,composed:!0}))}};_(yo);var xo=class extends Nt{static get is(){return"vaadin-multi-select-combo-box-container"}static get styles(){return[super.styles,u`
        #wrapper {
          display: flex;
          width: 100%;
          min-width: 0;
          gap: var(--_wrapper-gap);
          align-self: start;
        }

        :host([auto-expand-vertically]) #wrapper {
          flex-wrap: wrap;
        }
      `]}static get properties(){return{autoExpandVertically:{type:Boolean,reflectToAttribute:!0}}}render(){return p`
      <div id="wrapper">
        <slot name="prefix"></slot>
        <slot></slot>
      </div>
      <slot name="suffix"></slot>
    `}};_(xo);var Ca=u`
  :host([focused]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) / -1);
  }
`;var Sa=o=>class extends o{static get properties(){return{index:{type:Number},item:{type:Object},label:{type:String},selected:{type:Boolean,value:!1,reflectToAttribute:!0},focused:{type:Boolean,value:!1,reflectToAttribute:!0},renderer:{type:Function}}}static get observers(){return["__rendererOrItemChanged(renderer, index, item, selected, focused)","__updateLabel(label, renderer)"]}static get observedAttributes(){return[...super.observedAttributes,"hidden"]}attributeChangedCallback(e,t,r){e==="hidden"&&r!==null?this.index=void 0:super.attributeChangedCallback(e,t,r)}connectedCallback(){super.connectedCallback(),this._owner=this.parentNode.owner;let e=this._getHostDir();e&&this.setAttribute("dir",e)}_getHostDir(){return this._owner&&this._owner.$.overlay.getAttribute("dir")}requestContentUpdate(){if(!this.renderer||this.hidden)return;let e={index:this.index,item:this.item,focused:this.focused,selected:this.selected};this.renderer(this,this._owner,e)}__rendererOrItemChanged(e,t,r){r===void 0||t===void 0||(this._oldRenderer!==e&&(this.innerHTML="",delete this._$litPart$,this._oldRenderer=e),e&&this.requestContentUpdate())}__updateLabel(e,t){t||(this.textContent=e)}};var Ea=u`
  :host {
    align-items: center;
    border-radius: var(--vaadin-item-border-radius, var(--vaadin-radius-m));
    box-sizing: border-box;
    cursor: var(--vaadin-clickable-cursor);
    display: flex;
    column-gap: var(--vaadin-item-gap, var(--vaadin-gap-s));
    height: var(--vaadin-item-height, auto);
    padding: var(--vaadin-item-padding, var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container));
    -webkit-tap-highlight-color: transparent;
  }

  :host([focus-ring]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) / -1);
  }

  :host([disabled]) {
    cursor: var(--vaadin-disabled-cursor);
    opacity: 0.5;
    pointer-events: var(--_vaadin-item-disabled-pointer-events, none);
  }

  :host([hidden]) {
    display: none !important;
  }

  [part='checkmark'] {
    color: var(--vaadin-item-checkmark-color, inherit);
    display: var(--vaadin-item-checkmark-display, none);
    visibility: hidden;
  }

  [part='checkmark']::before {
    content: '';
    display: block;
    background: currentColor;
    height: var(--vaadin-icon-size, 1lh);
    mask: var(--_vaadin-icon-checkmark) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    width: var(--vaadin-icon-size, 1lh);
  }

  :host([selected]) [part='checkmark'] {
    visibility: visible;
  }

  [part='content'] {
    flex: 1;
    display: flex;
    align-items: center;
    column-gap: inherit;
    justify-content: var(--vaadin-item-text-align, start);
  }

  @media (forced-colors: active) {
    [part='checkmark']::before {
      background: CanvasText;
    }
  }
`;var wo=class extends Sa(w(N(g(y(m))))){static get is(){return"vaadin-multi-select-combo-box-item"}static get styles(){return[Ea,Ca]}render(){return p`
      <span part="checkmark" aria-hidden="true"></span>
      <div part="content">
        <slot></slot>
      </div>
    `}};_(wo);var Co={start:"top",end:"bottom"},So={start:"left",end:"right"},Ia=new ResizeObserver(o=>{setTimeout(()=>{o.forEach(i=>{i.target.__overlay&&i.target.__overlay._updatePosition()})})}),Aa=o=>class extends o{static get properties(){return{positionTarget:{type:Object,value:null,sync:!0},horizontalAlign:{type:String,value:"start",sync:!0},verticalAlign:{type:String,value:"top",sync:!0},noHorizontalOverlap:{type:Boolean,value:!1,sync:!0},noVerticalOverlap:{type:Boolean,value:!1,sync:!0},requiredVerticalSpace:{type:Number,value:0,sync:!0}}}constructor(){super(),this._hasOverlayPositionMixin=!0,this.__onScroll=this.__onScroll.bind(this),this._updatePosition=this._updatePosition.bind(this)}connectedCallback(){super.connectedCallback(),this.opened&&this.__addUpdatePositionEventListeners()}disconnectedCallback(){super.disconnectedCallback(),this.__removeUpdatePositionEventListeners()}updated(e){if(super.updated(e),e.has("positionTarget")){let r=e.get("positionTarget");this.__oldContentWidth=void 0,this.__oldContentHeight=void 0,(!this.positionTarget&&r||this.positionTarget&&!r&&this.__margins)&&this.__resetPosition()}(e.has("opened")||e.has("positionTarget"))&&this.__updatePositionSettings(this.opened,this.positionTarget),["horizontalAlign","verticalAlign","noHorizontalOverlap","noVerticalOverlap","requiredVerticalSpace"].some(r=>e.has(r))&&this._updatePosition()}__addUpdatePositionEventListeners(){window.visualViewport.addEventListener("resize",this._updatePosition),window.visualViewport.addEventListener("scroll",this.__onScroll,!0),this.__positionTargetAncestorRootNodes=zs(this.positionTarget),this.__positionTargetAncestorRootNodes.forEach(e=>{e.addEventListener("scroll",this.__onScroll,!0)}),this.positionTarget&&(this.__observePositionTargetMove=ma(this.positionTarget,()=>{this._updatePosition()}))}__removeUpdatePositionEventListeners(){window.visualViewport.removeEventListener("resize",this._updatePosition),window.visualViewport.removeEventListener("scroll",this.__onScroll,!0),this.__positionTargetAncestorRootNodes&&(this.__positionTargetAncestorRootNodes.forEach(e=>{e.removeEventListener("scroll",this.__onScroll,!0)}),this.__positionTargetAncestorRootNodes=null),this.__observePositionTargetMove&&(this.__observePositionTargetMove(),this.__observePositionTargetMove=null)}__updatePositionSettings(e,t){if(this.__removeUpdatePositionEventListeners(),t&&(t.__overlay=null,Ia.unobserve(t),e&&(this.__addUpdatePositionEventListeners(),t.__overlay=this,Ia.observe(t))),e){let r=getComputedStyle(this);this.__margins||(this.__margins={},["top","bottom","left","right"].forEach(s=>{this.__margins[s]=parseInt(r[s],10)})),this._updatePosition(),requestAnimationFrame(()=>this._updatePosition())}}__onScroll(e){e.target instanceof Node&&this._deepContains(e.target)||this._updatePosition()}__resetPosition(){this.__margins=null,Object.assign(this.style,{justifyContent:"",alignItems:"",top:"",bottom:"",left:"",right:""}),H(this,"bottom-aligned",!1),H(this,"top-aligned",!1),H(this,"end-aligned",!1),H(this,"start-aligned",!1)}_updatePosition(){if(!this.positionTarget||!this.opened||!this.__margins)return;let e=this.positionTarget.getBoundingClientRect();if(e.width===0&&e.height===0&&this.opened){this.opened=!1;return}let t=this.__shouldAlignStartVertically(e);this.style.justifyContent=t?"flex-start":"flex-end";let r=this.__isRTL,s=this.__shouldAlignStartHorizontally(e,r),n=!r&&s||r&&!s;this.style.alignItems=n?"flex-start":"flex-end";let a=this.getBoundingClientRect(),l=this.__calculatePositionInOneDimension(e,a,this.noVerticalOverlap,Co,this,t),d=this.__calculatePositionInOneDimension(e,a,this.noHorizontalOverlap,So,this,s);Object.assign(this.style,l,d),H(this,"bottom-aligned",!t),H(this,"top-aligned",t),H(this,"end-aligned",!n),H(this,"start-aligned",n)}__shouldAlignStartHorizontally(e,t){let r=Math.max(this.__oldContentWidth||0,this.$.overlay.offsetWidth);this.__oldContentWidth=this.$.overlay.offsetWidth;let s=Math.min(window.innerWidth,document.documentElement.clientWidth),n=!t&&this.horizontalAlign==="start"||t&&this.horizontalAlign==="end";return this.__shouldAlignStart(e,r,s,this.__margins,n,this.noHorizontalOverlap,So)}__shouldAlignStartVertically(e){let t=this.requiredVerticalSpace||Math.max(this.__oldContentHeight||0,this.$.overlay.offsetHeight);this.__oldContentHeight=this.$.overlay.offsetHeight;let r=Math.min(window.innerHeight,document.documentElement.clientHeight),s=this.verticalAlign==="top";return this.__shouldAlignStart(e,t,r,this.__margins,s,this.noVerticalOverlap,Co)}__shouldAlignStart(e,t,r,s,n,a,l){let d=r-e[a?l.end:l.start]-s[l.end],c=e[a?l.start:l.end]-s[l.start],h=n?d:c,b=h>(n?c:d)||h>t;return n===b}__adjustBottomProperty(e,t,r){let s;if(e===t.end){if(t.end===Co.end){let n=Math.min(window.innerHeight,document.documentElement.clientHeight);if(r>n&&this.__oldViewportHeight){let a=this.__oldViewportHeight-n;s=r-a}this.__oldViewportHeight=n}if(t.end===So.end){let n=Math.min(window.innerWidth,document.documentElement.clientWidth);if(r>n&&this.__oldViewportWidth){let a=this.__oldViewportWidth-n;s=r-a}this.__oldViewportWidth=n}}return s}__calculatePositionInOneDimension(e,t,r,s,n,a){let l=a?s.start:s.end,d=a?s.end:s.start,c=parseFloat(n.style[l]||getComputedStyle(n)[l]),h=this.__adjustBottomProperty(l,s,c),f=t[a?s.start:s.end]-e[r===a?s.end:s.start],b=h?`${h}px`:`${c+f*(a?-1:1)}px`;return{[l]:b,[d]:""}}};var ka=o=>class extends Aa(o){static get manageFocus(){return!1}constructor(){super(),this.requiredVerticalSpace=200}willUpdate(e){super.willUpdate(e),(e.has("opened")||e.has("positionTarget"))&&this.opened&&this.positionTarget&&this._updateOverlayWidth()}_shouldCloseOnOutsideClick(e){let t=e.composedPath();return!t.includes(this.positionTarget)&&!t.includes(this)}_mouseDownListener(e){super._mouseDownListener(e),this._shouldCloseOnOutsideClick(e)&&!At(e.composedPath()[0])&&e.preventDefault()}_updateOverlayWidth(){this.style.setProperty(`--_${this.localName}-default-width`,`${this.positionTarget.offsetWidth}px`)}};var ji=u`
  @keyframes fade-in {
    0% {
      opacity: 0;
    }
  }

  @keyframes spin {
    to {
      rotate: 1turn;
    }
  }

  [part='loader'] {
    animation:
      spin var(--vaadin-spinner-animation-duration, 0.7s) linear infinite,
      fade-in 0.15s 0.3s both;
    border: var(--vaadin-spinner-width, 2px) solid var(--vaadin-spinner-color, var(--vaadin-text-color));
    border-radius: 50%;
    box-sizing: border-box;
    height: var(--vaadin-spinner-size, 1lh);
    mask-image: radial-gradient(circle at 50% var(--vaadin-spinner-width, 2px), transparent 40%, #000 70%);
    pointer-events: none;
    width: var(--vaadin-spinner-size, 1lh);
  }

  :host(:not([loading])) [part~='loader'] {
    display: none;
  }

  @media (forced-colors: active) {
    [part='loader'] {
      forced-color-adjust: none;
      --vaadin-spinner-color: CanvasText;
    }
  }
`;var Ta=[ji,u`
    :host {
      --vaadin-item-checkmark-display: block;
    }

    [part='overlay'] {
      position: relative;
      width: var(--vaadin-combo-box-overlay-width, var(--_vaadin-combo-box-overlay-default-width, auto));
    }

    [part='content'] {
      display: flex;
      flex-direction: column;
      height: 100%;
    }

    :host([loading]) [part='content'] {
      --_items-min-height: calc(var(--vaadin-icon-size, 1lh) + 4px);
    }

    [part='loader'] {
      position: absolute;
      inset: var(--vaadin-item-overlay-padding, 4px);
      inset-block-end: auto;
      inset-inline-start: auto;
      margin: 2px;
    }
  `];var Pa=[Ta,u`
    #overlay {
      width: var(
        --vaadin-multi-select-combo-box-overlay-width,
        var(--_vaadin-multi-select-combo-box-overlay-default-width, auto)
      );
    }
  `];var Eo=class extends ka(Hi(N(w(g(y(m)))))){static get is(){return"vaadin-multi-select-combo-box-overlay"}static get styles(){return[Ht,Pa]}render(){return p`
      <div part="overlay" id="overlay">
        <div part="loader"></div>
        <div part="content" id="content"><slot></slot></div>
      </div>
    `}};_(Eo);var D=class{toString(){return""}};var Ma=o=>class extends o{static get properties(){return{items:{type:Array,sync:!0,observer:"__itemsChanged"},focusedIndex:{type:Number,sync:!0,observer:"__focusedIndexChanged"},loading:{type:Boolean,sync:!0,observer:"__loadingChanged"},opened:{type:Boolean,sync:!0,observer:"__openedChanged"},selectedItem:{type:Object,sync:!0,observer:"__selectedItemChanged"},itemClassNameGenerator:{type:Object,observer:"__itemClassNameGeneratorChanged"},owner:{type:Object},getItemLabel:{type:Object},renderer:{type:Object,sync:!0,observer:"__rendererChanged"},theme:{type:String}}}constructor(){super(),this.__boundOnItemClick=this.__onItemClick.bind(this)}get _viewportTotalPaddingBottom(){if(this._cachedViewportTotalPaddingBottom===void 0){let e=window.getComputedStyle(this.$.selector);this._cachedViewportTotalPaddingBottom=[e.paddingBottom,e.borderBottomWidth].map(t=>parseInt(t,10)).reduce((t,r)=>t+r)}return this._cachedViewportTotalPaddingBottom}ready(){super.ready(),this.setAttribute("role","listbox"),this.id=`${this.localName}-${W()}`,this.__hostTagName=this.constructor.is.replace("-scroller",""),this.addEventListener("click",e=>e.stopPropagation()),this.__patchWheelOverScrolling()}requestContentUpdate(){this.__virtualizer&&(this.items&&(this.__virtualizer.size=this.items.length),this.opened&&this.__virtualizer.update())}scrollIntoView(e,t=!1){if(!this.__virtualizer||!(this.opened&&e>=0))return;let r=[...this.children].find(c=>!c.hidden&&c.index===e);if(!t&&r){let c=r.getBoundingClientRect(),h=this.getBoundingClientRect();if(c.top>=h.top&&c.bottom+this._viewportTotalPaddingBottom<=h.bottom)return}let s=e;if(!t){let c=this._visibleItemsCount();e>this.__virtualizer.lastVisibleIndex-1?(this.__virtualizer.scrollToIndex(e),s=e-c+1):e>this.__virtualizer.firstVisibleIndex&&(s=this.__virtualizer.firstVisibleIndex)}this.__virtualizer.scrollToIndex(Math.max(0,s)),this.__virtualizer.flush();let n=[...this.children].find(c=>!c.hidden&&c.index===e);if(!n)return;if(t){n.scrollIntoView({block:"center"});return}let a=n.getBoundingClientRect(),l=this.getBoundingClientRect(),d=a.bottom+this._viewportTotalPaddingBottom;d>l.bottom?this.scrollTop+=d-l.bottom:a.top<l.top&&(this.scrollTop-=l.top-a.top)}_isItemSelected(e,t){return e instanceof D?!1:this.owner._isSameItem(e,t)}__initVirtualizer(){this.__virtualizer=new lt({createElements:this.__createElements.bind(this),updateElement:this._updateElement.bind(this),elementsContainer:this,scrollTarget:this,scrollContainer:this.$.selector,reorderElements:!0,__disableHeightPlaceholder:!0})}__itemsChanged(e){e&&this.__virtualizer&&this.requestContentUpdate()}__loadingChanged(){this.requestContentUpdate()}__openedChanged(e){if(e){this.__virtualizer||this.__initVirtualizer(),this.requestContentUpdate(),this.focusedIndex>=0&&!this.loading&&this.scrollIntoView(this.focusedIndex);return}let t=this.__virtualizer&&this.__virtualizer.__adapter;t&&t._scrollPosition>0&&(this.scrollTop=0,t._scrollPosition=0)}__selectedItemChanged(){this.requestContentUpdate()}__itemClassNameGeneratorChanged(e,t){(e||t)&&this.requestContentUpdate()}__focusedIndexChanged(e,t){e!==t&&this.requestContentUpdate(),e>=0&&!this.loading&&this.scrollIntoView(e)}__rendererChanged(e,t){(e||t)&&this.requestContentUpdate()}__createElements(e){return[...Array(e)].map(()=>{let t=document.createElement(`${this.__hostTagName}-item`);return t.addEventListener("click",this.__boundOnItemClick),t.tabIndex="-1",t.style.width="100%",t})}_updateElement(e,t){let r=this.items[t],s=this.focusedIndex,n=this._isItemSelected(r,this.selectedItem);e.setProperties({item:r,index:t,label:this.getItemLabel(r),selected:n,renderer:this.renderer,focused:!this.loading&&s===t}),typeof this.itemClassNameGenerator=="function"?e.className=this.itemClassNameGenerator(r):e.className!==""&&(e.className=""),e.id=`${this.__hostTagName}-item-${t}`,e.setAttribute("role",t!==void 0?"option":!1),e.setAttribute("aria-selected",n.toString()),e.setAttribute("aria-posinset",t+1),e.setAttribute("aria-setsize",this.items.length),T(e,"theme",this.theme),r instanceof D&&this.__requestItemByIndex(t)}__onItemClick(e){this.dispatchEvent(new CustomEvent("selection-changed",{detail:{item:e.currentTarget.item}}))}__patchWheelOverScrolling(){this.$.selector.addEventListener("wheel",e=>{let t=this.scrollTop===0,r=this.scrollHeight-this.scrollTop-this.clientHeight<=1;(t&&e.deltaY<0||r&&e.deltaY>0)&&e.preventDefault()})}__requestItemByIndex(e){requestAnimationFrame(()=>{this.dispatchEvent(new CustomEvent("index-requested",{detail:{index:e}}))})}_visibleItemsCount(){return this.__virtualizer.scrollToIndex(this.__virtualizer.firstVisibleIndex),this.__virtualizer.size>0?this.__virtualizer.lastVisibleIndex-this.__virtualizer.firstVisibleIndex+1:0}};var $a=u`
  :host {
    /* Fixes scrollbar disappearing when 'Show scroll bars: Always' enabled in Safari */
    box-shadow: 0 0 0 white;
    display: block;
    min-height: 1px;
    overflow: auto;
    /* Fixes item background from getting on top of scrollbars on Safari */
    transform: translate3d(0, 0, 0);
  }

  #selector {
    border: 0 solid transparent;
    border-width: var(--vaadin-item-overlay-padding, 4px);
    position: relative;
    forced-color-adjust: none;
    min-height: var(--_items-min-height, auto);
  }

  #selector > * {
    forced-color-adjust: auto;
  }
`;var za=$a;var Io=class extends Ma(g(m)){static get is(){return"vaadin-multi-select-combo-box-scroller"}static get styles(){return za}render(){return p`
      <div id="selector">
        <slot></slot>
      </div>
    `}ready(){super.ready(),this.setAttribute("aria-multiselectable","true")}_isItemSelected(i){return i instanceof D||this.owner.readonly?!1:this.owner.selectedItems.some(e=>this.owner._isSameItem(i,e))}_updateElement(i,e){super._updateElement(i,e),i.toggleAttribute("readonly",this.owner.readonly)}};_(Io);var Oa=u`
  :host {
    display: block;
    flex: none;
    box-sizing: border-box;
    /* Do not let the label affect the width of the overlay */
    contain: inline-size;
    margin: var(--vaadin-item-overlay-padding, 4px);
    padding: var(--vaadin-item-padding, var(--vaadin-padding-xs) var(--vaadin-padding-inline-container));
    border-radius: var(--vaadin-item-border-radius, var(--vaadin-radius-m));
    color: var(--vaadin-text-color);
    font-weight: 500;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    text-align: start;
    cursor: var(--vaadin-clickable-cursor);
    touch-action: manipulation;
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
  }

  /* Reserve the same space as the item checkmark icon */
  :host::before {
    content: '';
    display: inline-block;
    width: var(--vaadin-icon-size, 1lh);
    margin-inline-end: var(--vaadin-item-gap, var(--vaadin-gap-s));
  }

  :host([focused]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) * -1);
  }
`;var Ao=class extends g(y(m)){static get is(){return"vaadin-multi-select-combo-box-select-all-button"}static get styles(){return Oa}static get properties(){return{label:{type:String,sync:!0},focused:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0}}}render(){return p`${this.label}`}firstUpdated(){super.firstUpdated(),this.setAttribute("role","button")}};_(Ao);var Ra=u`
  :host([opened]) {
    pointer-events: auto;
  }

  [part~='toggle-button']::before {
    mask-image: var(--_vaadin-icon-chevron-down);
  }

  :host([readonly]) [part~='toggle-button'] {
    display: none;
  }
`;var La=[Ra,u`
    :host {
      max-width: 100%;
      --_input-min-width: var(--vaadin-multi-select-combo-box-input-min-width, 4rem);
      --_chip-min-width: var(--vaadin-multi-select-combo-box-chip-min-width, 48px);
      --_wrapper-gap: var(--vaadin-multi-select-combo-box-chips-gap, 2px);
    }

    /* Content stays at the top, keep the default guide height */
    :host::before {
      --_field-input-height: var(--_field-input-default-height);
    }

    #chips {
      display: flex;
      align-items: center;
      gap: var(--vaadin-multi-select-combo-box-chips-gap, 2px);
    }

    :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='input-field']::before {
      content: '\\2003' / '';
      width: 0;
      align-self: start;
      margin-inline-end: calc(var(--vaadin-input-field-gap, var(--vaadin-gap-s)) * -1);
    }

    ::slotted(input) {
      box-sizing: border-box;
      flex: 1 0 var(--_input-min-width);
    }

    ::slotted([slot='chip']) {
      flex: 0 1 auto;
      overflow: hidden;
    }

    ::slotted([slot='overflow']) {
      flex: none;
    }

    :host(:is([readonly], [disabled])) ::slotted(input) {
      flex-grow: 0;
      flex-basis: 0;
      padding: 0;
    }

    :host([readonly]:not([disabled])) [part~='toggle-button'] {
      display: block;
      color: var(--vaadin-input-field-button-text-color, var(--vaadin-text-color-secondary));
    }

    :host([readonly]:not([disabled])) [part$='button'] {
      cursor: var(--vaadin-clickable-cursor);
    }

    :host([auto-expand-vertically]) #chips {
      display: contents;
    }

    :host([auto-expand-horizontally]) {
      --vaadin-field-default-width: auto;
    }

    :host([has-select-all]) #overlay slot[name='overlay']::slotted(*) {
      border-top: 1px solid var(--vaadin-border-color-secondary);
    }
  `];var Da=o=>class extends o{static get properties(){return{pageSize:{type:Number,value:50,observer:"_pageSizeChanged",sync:!0},size:{type:Number,observer:"_sizeChanged",sync:!0},dataProvider:{type:Object,observer:"_dataProviderChanged",sync:!0}}}static get observers(){return["_dataProviderFilterChanged(filter)","_ensureFirstPage(opened)"]}constructor(){super(),this.__dataProviderInitialized=!1,this.__previousDataProviderFilter,this.__dataProviderController=new ct(this,{placeholder:new D,isPlaceholder:e=>e instanceof D,dataProviderParams:()=>({filter:this.filter})}),this.__dataProviderController.addEventListener("page-requested",this.__onDataProviderPageRequested.bind(this)),this.__dataProviderController.addEventListener("page-loaded",this.__onDataProviderPageLoaded.bind(this))}ready(){super.ready(),this._scroller.addEventListener("index-requested",e=>{if(!this._shouldFetchData())return;let t=e.detail.index;t!==void 0&&this.__dataProviderController.ensureFlatIndexLoaded(t)}),this.__dataProviderInitialized=!0,this.dataProvider&&this.__synchronizeControllerState()}_dataProviderFilterChanged(e){if(this.__previousDataProviderFilter===void 0&&e===""){this.__previousDataProviderFilter=e;return}this.__previousDataProviderFilter!==e&&(this.__previousDataProviderFilter=e,this.__dataProviderController.rootCache.size=void 0,this.clearCache())}_shouldFetchData(){return this.dataProvider?this.opened||this.filter&&this.filter.length:!1}_ensureFirstPage(e){!this._shouldFetchData()||!e||(this._forceNextRequest||this.size===void 0?(this._forceNextRequest=!1,this.__dataProviderController.loadFirstPage()):this.size>0&&this.__dataProviderController.ensureFlatIndexLoaded(0))}__onDataProviderPageRequested(){this.__synchronizeControllerState()}__onDataProviderPageLoaded(){let{rootCache:e}=this.__dataProviderController;e.items=[...e.items],this.__synchronizeControllerState(),!this.opened&&!this._isInputFocused()&&this._commitValue()}clearCache(){this.dataProvider&&(this.__dataProviderController.clearCache(),this._shouldFetchData()?(this._forceNextRequest=!1,this.__dataProviderController.loadFirstPage()):this._forceNextRequest=!0,this.__synchronizeControllerState())}_sizeChanged(e){let{rootCache:t}=this.__dataProviderController;t.size!==e&&(t.size=e,t.items=[...t.items],this.__synchronizeControllerState())}_filteredItemsChanged(e){if(super._filteredItemsChanged(e),this.dataProvider&&e){let{rootCache:t}=this.__dataProviderController;t.items!==e&&(t.items=e,this.__synchronizeControllerState())}}__synchronizeControllerState(){if(this.__dataProviderInitialized&&this.dataProvider){let{rootCache:e}=this.__dataProviderController;this.setProperties({size:e.size,filteredItems:e.items,loading:this.__dataProviderController.isLoading()})}}_pageSizeChanged(e,t){if(Math.floor(e)!==e||e<1)throw this.pageSize=t,new Error("`pageSize` value must be an integer > 0");this.__dataProviderController.setPageSize(e),this.clearCache()}_dataProviderChanged(e,t){this._ensureItemsOrDataProvider(()=>{this.dataProvider=t}),this.__dataProviderController.setDataProvider(e),this.clearCache()}_ensureItemsOrDataProvider(e){if(this.items!==void 0&&this.dataProvider!==void 0)throw e(),new Error("Using `items` and `dataProvider` together is not supported")}};var Fa=o=>class extends o{static get observers(){return["__clearPendingFocusOnFilter(filter)"]}__focusIndex(e){if(!(typeof e!="number"||Number.isNaN(e)||e<0)&&!this.filter){if(!this._overlayOpened||!this._dropdownItems||this._dropdownItems.length===0){this.__pendingFocusIndex=e;return}if(!(e>=this._dropdownItems.length)){if(this._highlightItemAt(e),this._scrollIntoView(e,!0),this.loading){this.__pendingFocusIndex=e;return}delete this.__pendingFocusIndex,requestAnimationFrame(()=>{this.isConnected&&this._updateActiveDescendant()})}}}__focusPendingIndexIfNeeded(){this.__pendingFocusIndex!==void 0&&!this.loading&&this.__focusIndex(this.__pendingFocusIndex)}__clearPendingFocusOnFilter(){delete this.__pendingFocusIndex}_onOpened(){super._onOpened(),this.__focusPendingIndexIfNeeded()}__onDataProviderPageLoaded(){super.__onDataProviderPageLoaded(),this.__focusPendingIndexIfNeeded()}};var ah=o=>class extends o{static get properties(){return{_highlightState:{type:Object,value:()=>({type:"none"}),sync:!0}}}get _hasHighlightedItem(){return this._highlightState.type==="item"}get _highlightedItemIndex(){return this._hasHighlightedItem?this._highlightState.index:-1}get _highlightedItem(){return this._hasHighlightedItem?this._dropdownItems?.[this._highlightState.index]:void 0}_highlightNextItem(){let e=this._dropdownItems;e&&this._highlightItemAt(Math.min(e.length-1,this._highlightedItemIndex+1))}_highlightPrevItem(){let e=this._dropdownItems;e&&this._highlightItemAt(this._hasHighlightedItem?Math.max(0,this._highlightState.index-1):e.length-1)}_highlightItem(e){let t=this._dropdownItems;this._highlightItemAt(t?t.indexOf(e):-1)}_highlightItemAt(e){e>-1?this._setHighlightState({type:"item",index:e}):this._clearItemHighlight()}_clearItemHighlight(){this._hasHighlightedItem&&this._clearHighlight()}_clearHighlight(){this._setHighlightState({type:"none"})}_setHighlightState(e){let t=this._highlightState;(e.type!==t.type||e.index!==t.index)&&(this._highlightState=e)}},Ui=$(ah);var Ba=o=>class extends Ui(se(Me(oe(Q(o))))){static get properties(){return{opened:{type:Boolean,notify:!0,value:!1,reflectToAttribute:!0,sync:!0,observer:"_openedChanged"},autoOpenDisabled:{type:Boolean,sync:!0},readonly:{type:Boolean,value:!1,reflectToAttribute:!0},_toggleElement:{type:Object,observer:"_toggleElementChanged"},_dropdownItems:{type:Array,sync:!0},_overlayOpened:{type:Boolean,sync:!0,observer:"_overlayOpenedChanged"}}}constructor(){super(),this._scroller,this._closeOnBlurIsPrevented,this._boundOverlaySelectedItemChanged=this._overlaySelectedItemChanged.bind(this),this._boundOnClearButtonMouseDown=this.__onClearButtonMouseDown.bind(this),this._boundOnClick=this._onClick.bind(this),this._boundOnOverlayTouchAction=this._onOverlayTouchAction.bind(this),this._boundOnOverlayClick=this.__onOverlayClick.bind(this),this._boundOnTouchend=this._onTouchend.bind(this)}get _tagNamePrefix(){return"vaadin-combo-box"}_inputElementChanged(e){super._inputElementChanged(e),e&&(e.autocomplete="off",e.autocapitalize="off",e.setAttribute("role","combobox"),e.setAttribute("aria-autocomplete","list"),e.setAttribute("aria-expanded",!!this.opened),e.setAttribute("spellcheck","false"),e.setAttribute("autocorrect","off"))}firstUpdated(){super.firstUpdated(),this._initScroller()}ready(){super.ready(),this._initOverlay(),this.addEventListener("click",this._boundOnClick),this.addEventListener("touchend",this._boundOnTouchend),this.clearElement&&this.clearElement.addEventListener("mousedown",this._boundOnClearButtonMouseDown)}updated(e){super.updated(e),(e.has("opened")||e.has("_dropdownItems")||e.has("loading"))&&(this._overlayOpened=this.opened&&(!!this.loading||this._hasDropdownItems)),["_overlayOpened","_dropdownItems","_highlightState","_theme"].some(t=>e.has(t))&&this._updateScroller(),(e.has("_highlightState")||e.has("_overlayOpened")&&this._overlayOpened)&&this._updateActiveDescendant()}disconnectedCallback(){super.disconnectedCallback(),this.close()}open(){!this.disabled&&!this.readonly&&(this.opened=!0)}close(){this.opened=!1}_initOverlay(){let e=this.$.overlay;e.addEventListener("touchend",this._boundOnOverlayTouchAction),e.addEventListener("touchmove",this._boundOnOverlayTouchAction),e.addEventListener("click",this._boundOnOverlayClick,!0),e.addEventListener("mousedown",t=>t.preventDefault()),e.addEventListener("opened-changed",t=>{this._overlayOpened=t.detail.value}),e.addEventListener("vaadin-overlay-closed",()=>{this._scroller.items=[],this._onOverlayClosed()}),this._overlayElement=e}_initScroller(){let e=document.createElement(`${this._tagNamePrefix}-scroller`);e.owner=this,e.getItemLabel=this._getItemLabel.bind(this),e.addEventListener("selection-changed",this._boundOverlaySelectedItemChanged),this._renderScroller(e),this._scroller=e}_renderScroller(e){e.setAttribute("slot","overlay"),e.setAttribute("tabindex","-1"),this.appendChild(e)}_updateScroller(){let e=this._overlayOpened;e&&(this._scroller.style.maxHeight=getComputedStyle(this).getPropertyValue(`--${this._tagNamePrefix}-overlay-max-height`)||"65vh");let t=this.hasAttribute("closing");this._scroller.setProperties({items:e||t?this._dropdownItems:[],opened:e,focusedIndex:this._highlightedItemIndex,theme:this._theme})}get _hasDropdownItems(){return!!(this._dropdownItems&&this._dropdownItems.length)}_overlayOpenedChanged(e,t){e?this._onOpened():t&&this._hasDropdownItems&&this.close()}_isInputFocused(){return this.inputElement&&Z(this.inputElement)}_updateActiveDescendant(){let e=this.inputElement;if(!e)return;let t=this._highlightedItemIndex,r=this._getItemElements().find(s=>s.index===t);T(e,"aria-activedescendant",r?.id)}_openedChanged(e,t){if(t===void 0)return;e?!this._isInputFocused()&&!de&&this.inputElement&&this.inputElement.focus():(this.__blurOnClick=!1,this.autoselect&&(this.__autoselectPending=!0),this._onClosed());let r=this.inputElement;r&&(r.setAttribute("aria-expanded",!!e),T(r,"aria-controls",e&&this._scroller.id))}_onOverlayTouchAction(e){if(e.type==="touchend"){this.__blurOnClick=!0;return}this.__blurInputKeepOpened()}__onOverlayClick(){this.__blurOnClick&&(this.__blurOnClick=!1,this.__blurInputKeepOpened())}__blurInputKeepOpened(){this._closeOnBlurIsPrevented=!0,this.inputElement.blur(),this._closeOnBlurIsPrevented=!1}_isClearButton(e){return e.composedPath()[0]===this.clearElement}__onClearButtonMouseDown(e){e.preventDefault(),this.inputElement.focus()}_onClearButtonClick(e){e.preventDefault(),this._onClearAction()}_onToggleButtonClick(e){e.preventDefault(),this.opened?this.close():this.open()}_onHostClick(e){this.autoOpenDisabled||(e.preventDefault(),this.open())}_onClick(e){this.autoselect&&this.inputElement&&this.__autoselectPending&&(this.inputElement.selectionStart!==this.inputElement.selectionEnd||this.inputElement.select()),this.__autoselectPending=!1,this._isClearButton(e)?this._onClearButtonClick(e):e.composedPath().includes(this._toggleElement)?this._onToggleButtonClick(e):this._onHostClick(e)}_onTouchend(e){!this.clearElement||e.composedPath()[0]!==this.clearElement||(e.preventDefault(),this._onClearAction())}_onKeyDown(e){super._onKeyDown(e),e.key==="ArrowDown"?(this._onArrowDown(),e.preventDefault()):e.key==="ArrowUp"&&(this._onArrowUp(),e.preventDefault())}_getItemLabel(e){return e?e.toString():""}_isSameItem(e,t){return e===t}_onArrowDown(){this.opened?(this._highlightNextItem(),this._prefillFocusedItemLabel()):this.open()}_onArrowUp(){this.opened?(this._highlightPrevItem(),this._prefillFocusedItemLabel()):this.open()}_prefillFocusedItemLabel(){this._hasHighlightedItem&&(this._inputElementValue=this._getItemLabel(this._highlightedItem),this._markAllSelectionRange())}_setSelectionRange(e,t){this._isInputFocused()&&this.inputElement.setSelectionRange&&this.inputElement.setSelectionRange(e,t)}_markAllSelectionRange(){this._inputElementValue!==void 0&&this._setSelectionRange(0,this._inputElementValue.length)}_clearSelectionRange(){if(this._inputElementValue!==void 0){let e=this._inputElementValue?this._inputElementValue.length:0;this._setSelectionRange(e,e)}}_closeOrCommit(){this.opened?this.close():this._commitValue()}_onEnter(e){if(!this._hasValidInputValue()){e.preventDefault(),e.stopPropagation();return}this.opened&&(e.preventDefault(),e.stopPropagation()),this._closeOrCommit()}_hasValidInputValue(){return!0}_onEscape(e){this.autoOpenDisabled&&(this.opened||this.value!==this._inputElementValue&&this._inputElementValue.length>0)?(e.stopPropagation(),this._clearItemHighlight(),this._onEscapeCancel()):this.opened?(e.stopPropagation(),this._hasHighlightedItem?(this._clearItemHighlight(),this._revertInputValue()):this._onEscapeCancel()):this.clearButtonVisible&&this.value&&!this.readonly&&(e.stopPropagation(),this._onClearAction())}_onEscapeCancel(){}_toggleElementChanged(e){e&&(e.addEventListener("mousedown",t=>t.preventDefault()),e.addEventListener("click",()=>{de&&!this._isInputFocused()&&document.activeElement.blur()}))}_onClearAction(){}_onOpened(){}_onClosed(){}_onOverlayClosed(){}_commitValue(){}_revertInputValue(){this._inputElementValue=this.value,this._clearSelectionRange()}_onInput(e){!this.opened&&!this._isClearButton(e)&&!this.autoOpenDisabled&&(this.opened=!0)}_getItemElements(){return Array.from(this._scroller.querySelectorAll(`${this._tagNamePrefix}-item`))}_scrollIntoView(e,t=!1){this._scroller&&this._scroller.scrollIntoView(e,t)}_overlaySelectedItemChanged(e){e.stopPropagation(),!this.hasAttribute("closing")&&(e.detail.item instanceof D||this.opened&&(this._highlightItem(e.detail.item),this.close()))}_setFocused(e){super._setFocused(e),e||(this.__autoselectPending=!1),!e&&!this.readonly&&!this._closeOnBlurIsPrevented&&this._handleFocusOut()}_handleFocusOut(){!K()&&this.opened&&this._overlayOpened||this._closeOrCommit()}_shouldRemoveFocus(e){return e.relatedTarget&&e.relatedTarget.localName===`${this._tagNamePrefix}-item`?!1:e.relatedTarget===this._overlayElement?(e.composedPath()[0].focus(),!1):!0}};function lh(o){return o!=null}function Na(o,i){return o.findIndex(e=>e instanceof D?!1:i(e))}var Ha=o=>class extends Ba(o){static get properties(){return{items:{type:Array,sync:!0,observer:"_itemsChanged"},filteredItems:{type:Array,observer:"_filteredItemsChanged",sync:!0},filter:{type:String,value:"",notify:!0,sync:!0},itemLabelGenerator:{type:Object},itemLabelPath:{type:String,value:"label",observer:"_itemLabelPathChanged",sync:!0},itemValuePath:{type:String,value:"value",sync:!0},itemIdPath:{type:String,sync:!0},partialMatchMode:{type:String,value:"none"}}}updated(e){super.updated(e),e.has("filter")&&this._filterChanged(this.filter),e.has("itemLabelGenerator")&&this.requestContentUpdate()}requestContentUpdate(){this._scroller&&(this._scroller.requestContentUpdate(),this._getItemElements().forEach(e=>{e.requestContentUpdate()}))}_onClearButtonClick(e){super._onClearButtonClick(e),this.opened&&this.requestContentUpdate()}_onInput(e){let t=this._inputElementValue;this.filter===t?this._filterChanged(this.filter):this.filter=t,!this.opened&&!this._isClearButton(e)&&!this.autoOpenDisabled&&(this.opened=!0)}_onOpened(){super._onOpened(),this.filter&&!this._hasHighlightedItem&&this._highlightItemAt(this.__getItemIndexByFilter(this._dropdownItems))}_getItemLabel(e){if(typeof this.itemLabelGenerator=="function"&&e)return this.itemLabelGenerator(e)||"";let t=e&&this.itemLabelPath?X(this.itemLabelPath,e):void 0;return t==null&&(t=e?e.toString():""),t}_getItemValue(e){let t=e&&this.itemValuePath?X(this.itemValuePath,e):void 0;return t===void 0&&(t=e?e.toString():""),t}_isSameItem(e,t){if(this.itemIdPath&&e&&t){let r=X(this.itemIdPath,e);if(r!==void 0)return r===X(this.itemIdPath,t)}return super._isSameItem(e,t)}_itemLabelPathChanged(e){typeof e!="string"&&console.error("You should set itemLabelPath to a valid string")}_filterChanged(e){this._scrollIntoView(0),this._clearItemHighlight(),this.items?this.filteredItems=this._filterItems(this.items,e):this._filteredItemsChanged(this.filteredItems)}_itemsChanged(e,t){this._ensureItemsOrDataProvider(()=>{this.items=t}),e?this.filteredItems=e.slice(0):t&&(this.filteredItems=null)}_filteredItemsChanged(e){this._setDropdownItems(e)}_setDropdownItems(e){let t=this._highlightedItem;this._dropdownItems=e,this.__restoreItemHighlight(t)}__restoreItemHighlight(e){let t=this._dropdownItems;if(e instanceof D&&t[this._highlightedItemIndex]instanceof D)return;let r=this.__getItemIndexByValue(t,this._getItemValue(e));this._highlightItemAt(r>-1?r:this.__getItemIndexByFilter(t))}_filterItems(e,t){return e&&e.filter(s=>(t=t?t.toString().toLowerCase():"",this._getItemLabel(s).toString().toLowerCase().indexOf(t)>-1))}__getItemIndexByValue(e,t){return!e||!lh(t)?-1:Na(e,r=>this._getItemValue(r)===t)}__getItemIndexByLabel(e,t){return!e||!t?-1:Na(e,r=>this._getItemLabel(r).toString().toLowerCase()===t.toString().toLowerCase())}__getItemIndexByFilter(e){let t=this.__getItemIndexByLabel(e,this.filter);return t>-1?t:!this.opened||!e||e.length===0||!this.filter||this.allowCustomValue?-1:this.partialMatchMode==="first-match"||this.partialMatchMode==="only-match"&&e.length===1?e[0]instanceof D?-1:0:-1}};var Va=o=>class extends Ui(o){get _isSelectAllHighlighted(){return this._highlightState.type==="select-all"}_highlightNextItem(){!this._hasHighlightedItem&&!this._isSelectAllHighlighted&&this._hasSelectAllButton?this._highlightSelectAll():super._highlightNextItem()}_highlightPrevItem(){this._isSelectAllHighlighted||(this._highlightedItemIndex===0&&this._hasSelectAllButton?this._highlightSelectAll():super._highlightPrevItem())}_highlightSelectAll(){this._setHighlightState({type:"select-all"})}_clearSelectAllHighlight(){this._isSelectAllHighlighted&&this._clearHighlight()}get _hasHighlightedChip(){return this._highlightState.type==="chip"}get _highlightedChip(){return this._hasHighlightedChip?this._chips[this._highlightState.index]:void 0}_highlightPrevChip(){this._hasHighlightedChip?this._highlightChipAt(Math.max(0,this._highlightState.index-1)):this._highlightLastChip()}_highlightNextChip(){if(this._hasHighlightedChip){let e=this._chips.length-1;this._highlightChipAt(this._highlightState.index<e?this._highlightState.index+1:-1)}}_highlightLastChip(){this._highlightChipAt(this._chips.length-1)}_highlightChipAt(e){e>-1?this._setHighlightState({type:"chip",index:e}):this._clearChipHighlight()}_clearChipHighlight(){this._hasHighlightedChip&&this._clearHighlight()}};var ja=o=>class extends o{static get properties(){return{selectAllButtonVisible:{type:Boolean,value:!1,sync:!0},_toggleSelectAllHandler:{type:Function,attribute:!1,sync:!0},_allSelected:{type:Boolean,attribute:!1,sync:!0}}}#e;constructor(){super();let e=document.createElement("vaadin-multi-select-combo-box-select-all-button");e.setAttribute("slot","select-all"),e.id=`select-all-${this.localName}-${W()}`,e.addEventListener("click",()=>this._toggleSelectAll()),this.#e=e}get _hasSelectAllButton(){return this.selectAllButtonVisible&&!this.readonly&&(!this.dataProvider||this.#t)&&this.#d()}willUpdate(e){super.willUpdate(e),(e.has("filter")||!this.opened||!this._hasSelectAllButton)&&this._clearSelectAllHighlight()}updated(e){super.updated(e),e.has("_highlightState")&&(this.#e.focused=this._isSelectAllHighlighted,e.get("_highlightState")?.type==="item"&&this._isSelectAllHighlighted&&this._revertInputValue()),["selectAllButtonVisible","_toggleSelectAllHandler","_allSelected","readonly","dataProvider","filteredItems","selectedItems","itemIdPath","filter","__effectiveI18n"].some(r=>e.has(r))&&this.#r()}_updateActiveDescendant(){this._isSelectAllHighlighted?this.inputElement?.setAttribute("aria-activedescendant",this.#e.id):super._updateActiveDescendant()}_toggleSelectAll(){this.#i?this.#o():this.#a()}get#t(){return!!this.dataProvider&&!!this._toggleSelectAllHandler}get#i(){return this.#t&&this._allSelected!=null}#r(){if(this.toggleAttribute("has-select-all",this._hasSelectAllButton),!this._hasSelectAllButton){this.#e.remove();return}let e=this.#e;e.label=this.#s(),e.parentNode!==this&&this.appendChild(e)}#s(){let{selectAll:e,deselectAll:t,selectFiltered:r,deselectFiltered:s}=this.__effectiveI18n,n=this.#i?this._allSelected:this.#n();return this.filter?n?s:r:n?t:e}async#o(){try{await this._toggleSelectAllHandler()}catch(e){console.error(e);return}this.__announceSelection()}#a(){let e=this.#h(),t;if(this.#n())t=this.selectedItems.filter(r=>!this.#l(e,r));else{let r=e.filter(s=>!this.#l(this.selectedItems,s));t=[...this.selectedItems,...r]}this.__updateSelection(t),this.__announceSelection()}#n(){let e=this.#h();return e.length>0&&e.every(t=>this.#l(this.selectedItems,t))}#d(){return(this.filteredItems||[]).some(e=>!(e instanceof D))}#h(){return this.filteredItems||[]}#l(e,t){return e.some(r=>this._isSameItem(t,r))}};var dh={cleared:"Selection cleared",focused:"focused. Press Backspace to remove",selected:"added to selection",deselected:"removed from selection",total:"{count} items selected",selectAll:"Select All",deselectAll:"Deselect All",selectFiltered:"Select Filtered",deselectFiltered:"Deselect Filtered"},Ua=o=>class extends xe(ja(Va(Fa(Da(Ha(Oi(Te(o)))))))){static get properties(){return{autoExpandHorizontally:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},autoExpandVertically:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},collapseChips:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},itemClassNameGenerator:{type:Object,sync:!0},keepFilter:{type:Boolean,value:!1},loading:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},readonly:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},selectedItems:{type:Array,value:()=>[],notify:!0,sync:!0},allowCustomValue:{type:Boolean,value:!1},placeholder:{type:String,observer:"_placeholderChanged",reflectToAttribute:!0,sync:!0},renderer:{type:Function,sync:!0},selectedItemsOnTop:{type:Boolean,value:!1,sync:!0},value:{type:String},_overflowItems:{type:Array,value:()=>[],sync:!0},_lastFilter:{type:String,sync:!0},_topGroup:{type:Array,observer:"_topGroupChanged",sync:!0},_inputField:{type:Object}}}static get observers(){return["_selectedItemsChanged(selectedItems)","__updateOverflowChip(_overflow, _overflowItems, disabled, readonly)","__updateTopGroup(selectedItemsOnTop, selectedItems, opened)"]}static get defaultI18n(){return dh}get i18n(){return super.i18n}set i18n(e){super.i18n=e}get slotStyles(){let e=this.localName;return[...super.slotStyles,`
        ${e}[has-value] input::placeholder {
          color: transparent !important;
          forced-color-adjust: none;
        }
      `]}get clearElement(){return this.$.clearButton}get _chips(){return[...this.querySelectorAll('[slot="chip"]')]}get _hasValue(){return this.selectedItems&&this.selectedItems.length>0}get _tagNamePrefix(){return"vaadin-multi-select-combo-box"}ready(){super.ready(),this.addController(new Pe(this,e=>{this._setInputElement(e),this._setFocusElement(e),this.stateTarget=e,this.ariaTarget=e})),this.addController(new ae(this.inputElement,this._labelController)),this._tooltipController=new M(this),this.addController(this._tooltipController),this._tooltipController.setPosition("top"),this._tooltipController.setAriaTarget(this.inputElement),this._tooltipController.setShouldShow(e=>!e.opened),this._toggleElement=this.$.toggleButton,this._inputField=this.shadowRoot.querySelector('[part="input-field"]'),this._overflowController=new O(this,"overflow","vaadin-multi-select-combo-box-chip",{initializer:e=>{e.addEventListener("mousedown",t=>this._preventBlur(t)),this._overflow=e}}),this.addController(this._overflowController)}updated(e){super.updated(e),["loading","itemClassNameGenerator","renderer"].forEach(r=>{e.has(r)&&(this._scroller[r]=this[r])}),e.has("selectedItems")&&this.opened&&this.$.overlay._updateOverlayWidth(),["autoExpandHorizontally","autoExpandVertically","collapseChips","disabled","readonly","clearButtonVisible","itemClassNameGenerator"].some(r=>e.has(r))&&this.__updateChips(),e.has("_highlightState")&&this.__updateChipHighlight(e.get("_highlightState")),e.has("readonly")&&(this._setDropdownItems(this.filteredItems),this.dataProvider&&this.clearCache())}checkValidity(){return this.required&&!this.readonly?this._hasValue:!0}open(){!this.disabled&&!(this.readonly&&this.selectedItems.length===0)&&(this.opened=!0)}clear(){this.__updateSelection([]),this.__announceSelection()}__syncTopGroup(){this._topGroup=this.selectedItemsOnTop?[...this.selectedItems]:[]}clearCache(){this.readonly||(super.clearCache(),this.__syncTopGroup())}_itemsChanged(e,t){super._itemsChanged(e,t),this.__syncTopGroup()}_onHostClick(e){let t=e.composedPath();(t.includes(this._labelNode)||t.includes(this._inputField))&&super._onHostClick(e)}_onClearAction(){this.clear()}_onClosed(){this._ignoreCommitValue=!0,(!this.loading||this.allowCustomValue)&&this._commitValue()}_revertInputValue(){this._inputElementValue=this.filter,this._clearSelectionRange()}_commitValue(){this._lastFilter=this.filter,this._ignoreCommitValue?(this._inputElementValue="",this._clearItemHighlight(),this._ignoreCommitValue=!1):this.__commitUserInput(),(!this.keepFilter||!this.opened)&&(this.filter="")}__commitUserInput(){if(this._hasHighlightedItem){let e=this._highlightedItem;if(this._lastFilter&&this._lastFilter===this._inputElementValue&&this._findIndex(e,this.selectedItems)!==-1){this.__clearInternalValue();return}this.__selectItem(e)}else if(this._inputElementValue){let e=[...this._dropdownItems],t=e[this.__getItemIndexByLabel(e,this._inputElementValue)];if(this.allowCustomValue&&!t){let r=this._inputElementValue;this._lastCustomValue=r,this.__clearInternalValue(!0),this.dispatchEvent(new CustomEvent("custom-value-set",{detail:r,composed:!0,bubbles:!0}))}else!this.allowCustomValue&&!this.opened&&t?this.__selectItem(t):this._inputElementValue=""}}_setFocused(e){let t=!e&&!this._closeOnBlurIsPrevented;t&&(this._ignoreCommitValue=!0),super._setFocused(e),t&&document.hasFocus()&&(this._clearChipHighlight(),this._requestValidation()),t&&this.readonly&&this.close()}_onResize(){this.__updateChips()}_delegateAttribute(e,t){if(this.stateTarget){if(e==="required"){this._delegateAttribute("aria-required",t?"true":!1);return}super._delegateAttribute(e,t)}}_placeholderChanged(e){let t=this.__tmpA11yPlaceholder;t!==e&&(this.__savedPlaceholder=e,t&&(this.placeholder=t))}_selectedItemsChanged(e){if(this._toggleHasValue(this._hasValue),this._hasValue){let t=this._mergeItemLabels(e);this.__tmpA11yPlaceholder===void 0&&(this.__savedPlaceholder=this.placeholder),this.__tmpA11yPlaceholder=t,this.placeholder=t}else this.__tmpA11yPlaceholder!==void 0&&(delete this.__tmpA11yPlaceholder,this.placeholder=this.__savedPlaceholder);this.__updateChips(),this.requestContentUpdate()}_topGroupChanged(e){e&&this._setDropdownItems(this.filteredItems)}_hasValidInputValue(){let e=!this._hasHighlightedItem&&this._inputElementValue!=="";return this.allowCustomValue||!e}_shouldFetchData(){return this.readonly?!1:super._shouldFetchData()}_setDropdownItems(e){super._setDropdownItems(this.__generateDropdownItems(e))}__generateDropdownItems(e){if(this.readonly)return this.selectedItems;if(this.filter||!this.selectedItemsOnTop)return e;if(e?.length&&this._topGroup?.length){let t=e.filter(r=>this._findIndex(r,this._topGroup)===-1);return this._topGroup.concat(t)}return e}_mergeItemLabels(e){return e.map(t=>this._getItemLabel(t)).join(", ")}_findIndex(e,t){return t.findIndex(r=>this._isSameItem(e,r))}__clearInternalValue(e=!1){!this.keepFilter||e?(this.filter="",this._inputElementValue=""):this._inputElementValue=this.filter}__announceItem(e,t,r){let s=t?"selected":"deselected",n=this.__effectiveI18n.total.replace("{count}",r||0);_t(`${e} ${this.__effectiveI18n[s]} ${n}`)}__removeItem(e){let t=[...this.selectedItems];t.splice(this._findIndex(e,t),1),this.__updateSelection(t);let r=this._getItemLabel(e);this.__announceItem(r,!1,t.length)}__selectItem(e){let t=[...this.selectedItems],r=this._findIndex(e,t),s=this._getItemLabel(e),n=!1;if(r!==-1){if(this._lastFilter?.toLowerCase()===s.toLowerCase()){this.__clearInternalValue();return}t.splice(r,1)}else t.push(e),n=!0;this.__updateSelection(t),this.__clearInternalValue(),this.__announceItem(s,n,t.length)}__updateSelection(e){this.selectedItems=e,this._requestValidation(),this.dispatchEvent(new CustomEvent("change",{bubbles:!0}))}__announceSelection(){let{cleared:e,total:t}=this.__effectiveI18n,r=this.selectedItems.length;_t(r===0?e:t.replace("{count}",r))}__updateTopGroup(e,t,r){e?(!r||this.__needToSyncTopGroup())&&(this._topGroup=[...t]):this._topGroup=[]}__needToSyncTopGroup(){return this.itemIdPath?this._topGroup&&this._topGroup.some(e=>{let t=this.selectedItems[this._findIndex(e,this.selectedItems)];return t&&e!==t}):!1}__createChip(e){let t=document.createElement("vaadin-multi-select-combo-box-chip");t.setAttribute("slot","chip"),t.item=e,t.disabled=this.disabled,t.readonly=this.readonly;let r=this._getItemLabel(e);return t.label=r,t.setAttribute("title",r),typeof this.itemClassNameGenerator=="function"&&(t.className=this.itemClassNameGenerator(e)),t.addEventListener("item-removed",s=>this._onItemRemoved(s)),t.addEventListener("mousedown",s=>this._preventBlur(s)),t}__getUsedWidth(e){return parseFloat(getComputedStyle(e).width)}__getWrapperGap(){return parseFloat(getComputedStyle(this._inputField.$.wrapper).columnGap)||0}__getWrapperWidth(){return this.__getUsedWidth(this._inputField.$.wrapper)-this.__getWrapperGap()}__getOverflowWidth(e){let t=this._overflow;t.style.visibility="hidden",t.removeAttribute("hidden"),t.label=`${e}`,t.setAttribute("count",`${e}`);let{marginInlineStart:r,marginInlineEnd:s}=getComputedStyle(t),n=this.__getUsedWidth(t)+parseFloat(r)+parseFloat(s)+this.__getWrapperGap();return t.setAttribute("hidden",""),t.style.visibility="",n}__updateChips(){if(!this._inputField||!this.inputElement)return;if(this._chips.forEach(t=>{t.remove()}),this.selectedItems.length===0){this._overflowItems=[];return}if(this.autoExpandVertically){this.selectedItems.forEach(t=>{this.appendChild(this.__createChip(t))}),this._overflowItems=[];return}let e=parseFloat(getComputedStyle(this.inputElement).flexBasis);this.collapseChips?this._overflowItems=this.__updateChipsCollapsed(this.selectedItems,e):this.autoExpandHorizontally?this._overflowItems=this.__updateChipsHorizontalExpand(this.selectedItems,e):this._overflowItems=this.__updateChipsDefault(this.selectedItems,e)}__renderAllChips(e,t){let r=e.map(n=>{let a=this.__createChip(n);return this.appendChild(a),a}),s=this.__getWrapperWidth()-this.__getUsedWidth(this.$.chips)>=t;return{chips:r,allChipsFit:s}}__updateChipsCollapsed(e,t){let{chips:r,allChipsFit:s}=this.__renderAllChips(e,t);return s?[]:(r.forEach(n=>n.remove()),e.slice())}__updateChipsHorizontalExpand(e,t){let{chips:r,allChipsFit:s}=this.__renderAllChips(e,t);if(s)return[];let n=this.__getWrapperWidth(),a=this.__getOverflowWidth(e.length-1),l=r.length;for(;l>1;){l-=1,r[l].remove();let d=this.__getUsedWidth(this.$.chips);if(n-d>=t+a&&(a=this.__getOverflowWidth(e.length-l),n-d>=t+a))break}if(l===1){let d=parseInt(getComputedStyle(this).getPropertyValue("--_chip-min-width")),c=n-t-a;r[0].style.maxWidth=`${Math.max(d,c)}px`}return e.slice(l)}__updateChipsDefault(e,t){let r=this.__getWrapperWidth()-t,s=parseInt(getComputedStyle(this).getPropertyValue("--_chip-min-width"));for(let n=e.length-1,a=null;n>=0;n--){let l=this.__createChip(e[n]);this.insertBefore(l,a);let d=e.length>1?r-this.__getOverflowWidth(Math.max(n,1)):r;if(this.__getUsedWidth(this.$.chips)>d&&(d<s||a!==null))return l.remove(),e.slice(0,n+1);l.style.maxWidth=`${d}px`,a=l}return[]}__updateOverflowChip(e,t,r,s){if(e){let n=t.length;e.label=`${n}`,e.setAttribute("count",`${n}`),e.setAttribute("title",this._mergeItemLabels(t)),e.toggleAttribute("hidden",n===0),e.disabled=r,e.readonly=s}}_onClearButtonClick(e){e.stopPropagation(),super._onClearButtonClick(e)}_onChange(e){e.stopPropagation()}_onEscape(e){if(this.readonly){e.stopPropagation(),this.opened&&this.close();return}this.clearButtonVisible&&!this.opened&&this.selectedItems&&this.selectedItems.length&&(e.stopPropagation(),this._onClearAction()),super._onEscape(e)}_onEscapeCancel(){this._closeOrCommit()}_onEnter(e){if(this.opened){if(e.preventDefault(),e.stopPropagation(),this.readonly)this.close();else if(this._isSelectAllHighlighted)this._toggleSelectAll();else if(this._hasValidInputValue()){let t=this._highlightedItem;this._commitValue(),this._highlightItem(t)}return}super._onEnter(e)}_onArrowDown(){this.readonly?this.opened||this.open():super._onArrowDown()}_onArrowUp(){this.readonly?this.opened||this.open():super._onArrowUp()}_onKeyDown(e){if(super._onKeyDown(e),!this.readonly&&this._chips.length>0)switch(e.key){case"Backspace":this._onBackSpace();break;case"ArrowLeft":case"ArrowRight":this._onChipArrow(e);break;default:this._clearChipHighlight();break}}_onChipArrow(e){if(this.inputElement.selectionStart!==0)return;this._hasHighlightedChip&&e.preventDefault();let t=this._hasHighlightedItem;(this.__isRTL?e.key==="ArrowRight":e.key==="ArrowLeft")?this._highlightPrevChip():this._highlightNextChip(),t&&this._hasHighlightedChip&&(e.preventDefault(),this._inputElementValue=this.filter,this._setSelectionRange(0,0))}_onBackSpace(){if(this.inputElement.selectionStart!==0)return;let e=this._highlightedChip;e?(this.__removeItem(e.item),this._clearChipHighlight()):this._highlightLastChip()}__updateChipHighlight(e){let t=this._chips;if(e?.type==="chip"&&t[e.index]?.removeAttribute("focused"),this._hasHighlightedChip){let r=t[this._highlightState.index];r&&(r.setAttribute("focused",""),_t(`${this._getItemLabel(r.item)} ${this.__effectiveI18n.focused}`))}}_overlaySelectedItemChanged(e){e.stopPropagation(),!this.hasAttribute("closing")&&(this.readonly||e.detail.item instanceof D||this.opened&&(this._lastFilter=this._inputElementValue,this.__selectItem(e.detail.item)))}_onItemRemoved(e){this.__removeItem(e.detail.item)}_preventBlur(e){e.preventDefault()}};var ko=class extends Ua(w(E(g(y(m))))){static get is(){return"vaadin-multi-select-combo-box"}static get styles(){return[mt,La]}render(){return p`
      <div class="vaadin-multi-select-combo-box-container">
        <div part="label">
          <slot name="label"></slot>
          <span part="required-indicator" aria-hidden="true" @click="${this.focus}"></span>
        </div>

        <vaadin-multi-select-combo-box-container
          part="input-field"
          .autoExpandVertically="${this.autoExpandVertically}"
          .readonly="${this.readonly}"
          .disabled="${this.disabled}"
          .invalid="${this.invalid}"
          theme="${k(this._theme)}"
        >
          <slot name="overflow" slot="prefix"></slot>
          <div id="chips" part="chips" slot="prefix">
            <slot name="chip"></slot>
          </div>
          <slot name="input"></slot>
          <div id="clearButton" part="field-button clear-button" slot="suffix" aria-hidden="true"></div>
          <div id="toggleButton" part="field-button toggle-button" slot="suffix" aria-hidden="true"></div>
        </vaadin-multi-select-combo-box-container>

        <div part="helper-text">
          <slot name="helper"></slot>
        </div>

        <div part="error-message">
          <slot name="error-message"></slot>
        </div>

        <slot name="tooltip"></slot>
      </div>

      <vaadin-multi-select-combo-box-overlay
        id="overlay"
        role="application"
        exportparts="overlay, content, loader"
        .owner="${this}"
        .dir="${this.dir}"
        .opened="${this._overlayOpened}"
        ?loading="${this.loading}"
        theme="${k(this._theme)}"
        .positionTarget="${this._inputField}"
        no-vertical-overlap
      >
        <slot name="select-all"></slot>
        <slot name="overlay"></slot>
      </vaadin-multi-select-combo-box-overlay>
    `}};_(ko);var hh=u`
  :host {
    display: block;
    position: relative;
    --vaadin-overlay-animation-duration: 0.3s;
    transition-duration: var(--vaadin-overlay-animation-duration);
  }

  :host([closing]) [part='overlay'] {
    animation-fill-mode: both;
  }

  :host([slot^='top']) {
    display: flex;
    align-items: end;
    --vaadin-overlay-translate-closed: 0% -30%;
  }

  :host([slot^='bottom']) {
    --vaadin-overlay-translate-closed: 0% 30%;
  }

  /* Cards on the sides slide in horizontally, once the vertical collapse is done */
  @media (min-width: 600px) and (min-height: 600px) {
    :host([slot$='start']) {
      --vaadin-overlay-translate-closed: -30% 0%;
      --vaadin-overlay-animation-delay: var(--vaadin-overlay-animation-duration);
    }

    :host([slot$='end']) {
      --vaadin-overlay-translate-closed: 30% 0%;
      --vaadin-overlay-animation-delay: var(--vaadin-overlay-animation-duration);
    }
  }

  :host([closing]) {
    animation-direction: reverse;
    animation-duration: var(--vaadin-overlay-animation-duration);
    animation-delay: var(--vaadin-overlay-animation-duration);
    transition-delay: var(--vaadin-overlay-animation-duration);
  }

  /* Cards scale down in place instead of sliding back out */
  /* WebKit/Safari needs these to be explicitly set on the part=overlay element as well */
  :host([closing]),
  :host([closing]) [part='overlay'] {
    --vaadin-overlay-translate-closed: 0%;
    --vaadin-overlay-scale-closed: 0.98;
    --vaadin-overlay-animation-delay: 0s;
  }

  [part='overlay'] {
    pointer-events: auto;
    box-sizing: border-box;
    width: var(--vaadin-notification-width, 40ch);
    max-width: 100%;
    padding: var(--vaadin-notification-padding, var(--vaadin-padding-s));
    background: var(--vaadin-notification-background, var(--vaadin-background-container));
    border: var(--vaadin-notification-border-width, 1px) solid
      var(--vaadin-notification-border-color, var(--vaadin-border-color-secondary));
    box-shadow: var(--vaadin-notification-shadow, 0 8px 24px -4px rgba(0, 0, 0, 0.3));
    border-radius: var(--vaadin-notification-border-radius, var(--vaadin-radius-l));
    cursor: default;
  }

  @media (forced-colors: active) {
    [part='overlay'] {
      border: 3px solid !important;
    }
  }

  /* The other cards make room for a card that opens, and close the gap when it is removed */
  @media (prefers-reduced-motion: no-preference) {
    @supports (interpolate-size: allow-keywords) {
      :host {
        interpolate-size: allow-keywords;
        transition-property: height, margin-top, margin-bottom;
      }

      @starting-style {
        :host([opening]:not(:nth-child(1 of [slot='middle']))),
        :host([closing]) {
          height: 0;
          margin-top: 0 !important;
          margin-bottom: 0 !important;
        }
      }

      :host([closing]) {
        height: 0;
        margin-top: 0 !important;
        margin-bottom: 0 !important;
        transition-delay: var(--vaadin-overlay-animation-duration);
      }
    }

    /* Without interpolate-size, only the margins animate, and max-height stands in for the height */
    @supports not (interpolate-size: allow-keywords) {
      :host([opening]:not(:nth-child(1 of [slot='middle']))),
      :host([closing]) {
        animation-name: --notification-max-height, --notification-margins;
        animation-duration: calc(var(--vaadin-overlay-animation-duration) * 2 + var(--vaadin-overlay-animation-delay));
        animation-delay: 0s;
        animation-timing-function: ease-in-out, cubic-bezier(0.4, 1.1, 0, 1);
      }
    }
  }

  @media (prefers-reduced-motion) {
    /* The height animation of the fallback above is a keyframe animation, not a transition */
    :host(:is([opening], [closing])) {
      animation-name: --fade !important;
    }
  }

  @keyframes --notification-max-height {
    0% {
      max-height: 0;
    }

    50% {
      max-height: 20em;
    }
  }

  @keyframes --notification-margins {
    0% {
      margin-top: 0;
      margin-bottom: 0;
    }
  }
`,Wa=[Vi,hh];var qa=u`
  :host {
    /* How much space to reserve for overlay box shadow, to prevent clipping it with overflow:auto */
    --_paint-area: 2em;
    /* Space between notifications and the viewport */
    --_padding: var(--vaadin-notification-viewport-inset, var(--vaadin-padding-s));
    /* Space between notifications */
    --_gap: var(--vaadin-notification-container-gap, var(--vaadin-gap-s));
    display: grid;
    /* top-stretch, top and bottom regions, bottom-stretch */
    grid-template-rows: auto 1fr auto;
    box-sizing: border-box;
    width: 100%;
    height: 100%;
    overflow: hidden;
    padding: max(env(safe-area-inset-top, 0px), var(--_padding)) max(env(safe-area-inset-right, 0px), var(--_padding))
      max(env(safe-area-inset-bottom, 0px), var(--_padding)) max(env(safe-area-inset-left, 0px), var(--_padding));
    border: 0;
    background: transparent;
    pointer-events: none;
    interpolate-size: allow-keywords;
  }

  :host > * {
    grid-column: 1;
  }

  [region-group] {
    position: relative;
    grid-row: 2 / 3;
  }

  [region] {
    max-width: 100%;
    max-height: 100%;
    pointer-events: auto;
    scrollbar-width: none;
  }

  /* scrollbar-width is supported since Safari 18.2, use the following for earlier */
  [region]::-webkit-scrollbar {
    display: none;
  }

  [region='top-stretch'] {
    grid-row: 1;
    z-index: 2;
    --vaadin-notification-width: 100%;
  }

  [region='bottom-stretch'] {
    grid-row: 3;
    z-index: 2;
    --vaadin-notification-width: 100%;
  }

  [region='middle'],
  [region-group] > [region] {
    position: absolute;
  }

  [region='middle'] {
    position: fixed;
    top: 50%;
    left: 50%;
    translate: round(-50%, 1px) round(-50%, 1px);
    max-width: calc(100% - var(--_padding) * 2);
  }

  [region]:where(:hover, :focus-within) {
    z-index: 1;
    overflow: auto;
    overscroll-behavior: contain;
    padding: var(--_paint-area);
  }

  [region]:not([region='middle'], [region$='center']):where(:hover, :focus-within) {
    margin-inline: calc(var(--_paint-area) * -1);
  }

  [region]:not([region='middle']):where(:hover, :focus-within) {
    margin-block: calc(var(--_paint-area) * -1);
  }

  [region-group='top'] > [region] {
    top: 0;
  }

  [region-group='bottom'] > [region] {
    bottom: 0;
  }

  [region-group] > [region$='start'] {
    inset-inline-start: 0;
  }

  [region-group] > [region$='center'] {
    left: 50%;
    translate: round(-50%, 1px);
  }

  [region-group] > [region$='end'] {
    inset-inline-end: 0;
  }

  ::slotted(*) {
    margin-bottom: var(--_gap);
  }

  :is([region^='bottom'], [region='middle']) ::slotted(*) {
    margin-top: var(--_gap);
    margin-bottom: 0;
  }
`;var Ga=o=>class extends o{static get properties(){return{overlayClass:{type:String},_overlayElement:{type:Object}}}static get observers(){return["__updateOverlayClassNames(overlayClass, _overlayElement)"]}__updateOverlayClassNames(e,t){if(!t||e===void 0)return;let{classList:r}=t;if(this.__initialClasses||(this.__initialClasses=new Set(r)),Array.isArray(this.__previousClasses)){let n=this.__previousClasses.filter(a=>!this.__initialClasses.has(a));n.length>0&&r.remove(...n)}let s=typeof e=="string"?e.split(" ").filter(Boolean):[];s.length>0&&r.add(...s),this.__previousClasses=s}};var Ka=o=>class extends o{static get properties(){return{opened:{type:Boolean,value:!1,sync:!0,observer:"_openedChanged"}}}constructor(){super(),this._boundVaadinOverlayClose=this._onVaadinOverlayClose.bind(this),ie&&(this._boundIosResizeListener=()=>this._detectIosNavbar())}firstUpdated(i){super.firstUpdated(i),this.popover="manual"}bringToFront(){this.matches(":popover-open")&&(this.hidePopover(),this.showPopover())}_openedChanged(i){i?(document.body.appendChild(this),this.showPopover(),document.addEventListener("vaadin-overlay-close",this._boundVaadinOverlayClose),this._boundIosResizeListener&&(this._detectIosNavbar(),window.addEventListener("resize",this._boundIosResizeListener))):(document.body.removeChild(this),this.hidePopover(),document.removeEventListener("vaadin-overlay-close",this._boundVaadinOverlayClose),this._boundIosResizeListener&&window.removeEventListener("resize",this._boundIosResizeListener))}_detectIosNavbar(){let i=window.innerHeight,t=window.innerWidth>i,r=document.documentElement.clientHeight;t&&r>i?this.style.bottom=`${r-i}px`:this.style.bottom="0"}_onVaadinOverlayClose(i){i.detail.sourceEvent?.composedPath().indexOf(this)>=0&&i.preventDefault()}},Ya=o=>class extends Ke(Ga(o)){static get properties(){return{assertive:{type:Boolean,value:!1,sync:!0},duration:{type:Number,value:5e3,sync:!0},opened:{type:Boolean,value:!1,notify:!0,sync:!0,observer:"_openedChanged"},position:{type:String,value:"bottom-start",observer:"_positionChanged",sync:!0},renderer:{type:Function,sync:!0}}}static get observers(){return["_durationChanged(duration, opened)","_rendererChanged(renderer, opened, _overlayElement)"]}static show(i,e){let t=customElements.get("vaadin-notification");return He(i)?t._createAndShowNotification(r=>{U(i,r)},e):t._createAndShowNotification(r=>{r.innerText=i},e)}static _createAndShowNotification(i,e){let t=document.createElement("vaadin-notification");return e&&Number.isFinite(e.duration)&&(t.duration=e.duration),e?.position&&(t.position=e.position),e?.assertive&&(t.assertive=e.assertive),e?.theme&&t.setAttribute("theme",e.theme),e?.className&&(t.overlayClass=e.className),t.renderer=i,document.body.appendChild(t),t.opened=!0,t.addEventListener("opened-changed",r=>{r.detail.value||t.remove()}),t}get _container(){let i=customElements.get("vaadin-notification");return i._container||(i._container=document.createElement("vaadin-notification-container"),document.body.appendChild(i._container)),i._container}get _card(){return this._overlayElement}ready(){super.ready(),this._overlayElement=this.shadowRoot.querySelector("vaadin-notification-card")}disconnectedCallback(){super.disconnectedCallback(),queueMicrotask(()=>{this.isConnected||(this.opened=!1)})}requestContentUpdate(){!this.renderer||!this._card||this.renderer(this._card,this)}__computeAriaLive(i){return i?"assertive":"polite"}_rendererChanged(i,e,t){if(!t)return;let r=this._oldRenderer!==i;this._oldRenderer=i,r&&(t.innerHTML="",delete t._$litPart$),e&&(this._didAnimateNotificationAppend||this._animatedAppendNotificationCard(),this.requestContentUpdate())}open(){this.opened=!0}close(){this.opened=!1}_openedChanged(i){i?(this._container.opened=!0,this._animatedAppendNotificationCard()):this._card&&this._closeNotificationCard()}__cleanUpOpeningClosingState(){this._card.removeAttribute("opening"),this._card.removeAttribute("closing"),this._card.removeEventListener("animationend",this.__animationEndListener)}__shouldAnimateCard(){let i=getComputedStyle(this._card),e=i.getPropertyValue("animation-name"),t=i.getPropertyValue("animation-duration").split(",").some(r=>parseFloat(r)>0);return i.getPropertyValue("display")!=="none"&&e&&e!=="none"&&t}__onCardAnimationEnd(i){this.__animationEndListener=e=>{e.target===this._card&&i()},this._card.addEventListener("animationend",this.__animationEndListener)}_animatedAppendNotificationCard(){this._card?(this.__cleanUpOpeningClosingState(),this._card.setAttribute("opening",""),this._appendNotificationCard(),this.__shouldAnimateCard()?this.__onCardAnimationEnd(()=>{this.__cleanUpOpeningClosingState(),getComputedStyle(this._card).getPropertyValue("animation-name")}):this.__cleanUpOpeningClosingState(),this._didAnimateNotificationAppend=!0):this._didAnimateNotificationAppend=!1}_appendNotificationCard(){if(this._card){if(!this._container.shadowRoot.querySelector(`slot[name="${this.position}"]`)){console.warn(`Invalid alignment parameter provided: position=${this.position}`);return}this._container.firstElementChild&&this._container.bringToFront(),this._card.slot=this.position,this._container.firstElementChild&&/top/u.test(this.position)?this._container.insertBefore(this._card,this._container.firstElementChild):this._container.appendChild(this._card)}}_removeNotificationCard(){this._card&&(this._card.parentNode&&this._card.parentNode.removeChild(this._card),this._card.removeAttribute("closing"),this._container.opened=!!this._container.firstElementChild,this.dispatchEvent(new CustomEvent("closed")))}_closeNotificationCard(){this._durationTimeoutId&&clearTimeout(this._durationTimeoutId),this._animatedRemoveNotificationCard()}_animatedRemoveNotificationCard(){this.__cleanUpOpeningClosingState(),this._card.setAttribute("closing",""),this.__shouldAnimateCard()?this.__onCardAnimationEnd(()=>{this._removeNotificationCard(),this.__cleanUpOpeningClosingState()}):this._removeNotificationCard()}_positionChanged(){this.opened&&this._animatedAppendNotificationCard()}_durationChanged(i,e){e&&(clearTimeout(this._durationTimeoutId),i>0&&(this._durationTimeoutId=setTimeout(()=>this.close(),i)))}};var To=class extends Ka(w(E(g(y(m))))){static get is(){return"vaadin-notification-container"}static get styles(){return qa}render(){return p`
      <div region="top-stretch"><slot name="top-stretch"></slot></div>
      <div region-group="top">
        <div region="top-start"><slot name="top-start"></slot></div>
        <div region="top-center"><slot name="top-center"></slot></div>
        <div region="top-end"><slot name="top-end"></slot></div>
      </div>
      <div region="middle"><slot name="middle"></slot></div>
      <div region-group="bottom">
        <div region="bottom-start"><slot name="bottom-start"></slot></div>
        <div region="bottom-center"><slot name="bottom-center"></slot></div>
        <div region="bottom-end"><slot name="bottom-end"></slot></div>
      </div>
      <div region="bottom-stretch"><slot name="bottom-stretch"></slot></div>
    `}},Po=class extends w(g(y(m))){static get is(){return"vaadin-notification-card"}static get styles(){return Wa}render(){return p`
      <div part="overlay">
        <div part="content">
          <slot></slot>
        </div>
      </div>
    `}ready(){super.ready(),this.setAttribute("role","alert")}},Mo=class extends Ya(E(w(g(m)))){static get is(){return"vaadin-notification"}static get styles(){return u`
      :host {
        display: none !important;
      }
    `}render(){return p`
      <vaadin-notification-card
        theme="${k(this._theme)}"
        aria-live="${this.__computeAriaLive(this.assertive)}"
      ></vaadin-notification-card>
    `}};_(To);_(Po);_(Mo);var ch=u`
  /* Track */
  [part='switch'] {
    --_switch-width: var(--vaadin-switch-width, round(2em, 2px));
    --_switch-height: var(--vaadin-switch-height, round(1.25em, 2px));
    --_marker-width: var(--vaadin-switch-marker-width, var(--_marker-height));
    --_marker-height: var(--vaadin-switch-marker-height, round(1.25em - 4px, 2px));
    --_height-diff: calc(var(--_switch-height) - var(--_marker-height));
    width: var(--_switch-width);
    height: var(--_switch-height);
    --_marker-radius: var(--vaadin-switch-marker-border-radius, var(--vaadin-radius-l));
    border-radius: var(--vaadin-switch-border-radius, calc(var(--_marker-radius) + var(--_height-diff) / 2));
    border-width: var(--vaadin-switch-border-width, 2px);
    border-color: var(--vaadin-switch-border-color, var(--vaadin-text-color));
    margin-inline: max(0px, var(--_height-diff) / -2);
  }

  /* Checkmark/radio marker, not used in switch */
  /* This defines the baseline alignment, so we need to recreate it with the real marker element */
  [part='switch']::after {
    display: none;
  }

  /* Marker */
  [part='marker'] {
    box-sizing: border-box;
    border: var(--vaadin-switch-marker-border-width, 1px) solid var(--vaadin-switch-marker-border-color, transparent);
    width: var(--_marker-width);
    height: var(--_marker-height);
    min-width: 0;
    border-radius: var(--_marker-radius);
    background: var(--vaadin-switch-marker-color, var(--vaadin-text-color));
    color: var(--vaadin-switch-icon-color, var(--vaadin-switch-background, var(--vaadin-background-color)));
    --_empty-space: round((var(--_switch-width) - var(--_height-diff) - var(--_marker-width)) / 2, 1px);
    --_dir: 1;
    translate: calc(var(--_empty-space) * var(--_dir) * -1) 0;
    scale: var(--vaadin-switch-marker-scale, 0.75);

    /* For baseline alignment (and icon variant) */
    display: flex;
    align-items: center;

    &::before {
      content: '\\2003' / '';
      display: flex;
      align-items: center;
      pointer-events: none;
      user-select: none;
      width: 100%;
      height: 100%;
      min-height: 0;
    }

    /* Focus outline is on the marker when it's larger than the switch/track */
    outline-offset: calc(var(--vaadin-switch-marker-border-width, 1px) * -1);
    outline: min(var(--vaadin-focus-ring-width, 2px), var(--_marker-height) - var(--_switch-height)) solid transparent;
  }

  /* Focus outline */
  :host([focus-ring]) [part='switch'] {
    outline-offset: 1px;
    outline-width: min(var(--vaadin-focus-ring-width, 2px), var(--_switch-height) - var(--_marker-height));
  }

  :host([focus-ring][checked]) [part='switch'] {
    outline-offset: 1px;
  }

  :host([focus-ring]) [part='marker'] {
    outline-color: var(--vaadin-focus-ring-color);
  }

  /* Checked state */
  :host([checked]) {
    --vaadin-switch-marker-color: var(--vaadin-background-color);
    --vaadin-switch-marker-scale: 1;
  }

  [part='switch'],
  [part='marker'] {
    transition:
      background-color 100ms,
      border-color 100ms;
  }

  @media (prefers-reduced-motion: no-preference) {
    [part='marker'] {
      transition: all 100ms;
    }
  }

  :host([checked]) [part='marker'] {
    translate: calc(var(--_empty-space) * var(--_dir)) 0;
  }

  :host([dir='rtl']) [part='marker'] {
    --_dir: -1;
  }

  /* Read-only state */
  :host([readonly]) {
    --vaadin-switch-marker-color: var(--vaadin-text-color-disabled);
    --vaadin-switch-icon-color: var(--vaadin-background-color);
  }

  :host([readonly][checked]) {
    --vaadin-switch-background: var(--vaadin-border-color);
    --vaadin-switch-marker-color: var(--vaadin-background-color);
    --vaadin-switch-icon-color: var(--vaadin-border-color);
    --_border-style: none;
  }

  /* Disabled state */
  :host([disabled]) {
    --vaadin-switch-background: var(--vaadin-background-color);
    --vaadin-switch-border-color: var(--vaadin-background-container-strong);
    --vaadin-switch-marker-color: var(--vaadin-background-container-strong);
  }

  :host([disabled][checked]) {
    --vaadin-switch-background: var(--vaadin-background-container-strong);
    --vaadin-switch-border-color: transparent;
    --vaadin-switch-marker-color: var(--vaadin-background-color);
  }

  /* Icon variant */
  :host([theme~='icon']) [part='marker']::before {
    background: currentColor;
    mask-image: var(--_vaadin-icon-cross-small);
    mask-position: 50%;
    mask-size: var(--vaadin-switch-icon-size, 85% 85%);
    mask-repeat: no-repeat;
  }

  :host([theme~='icon'][checked]) [part='marker']::before {
    mask-image: var(--_vaadin-icon-checkmark-small);
  }

  /* Forced colors */
  @media (forced-colors: active) {
    [part='switch'] {
      background: Canvas !important;
      border: 1px solid CanvasText !important;
    }

    :host([checked]) [part='switch'] {
      background: SelectedItem !important;
    }

    [part='marker'] {
      background: CanvasText !important;
    }

    :host(:not([theme~='icon'])) [part='marker']::before {
      opacity: 0 !important;
    }

    :host([checked]) [part='marker'] {
      background: SelectedItemText !important;
    }

    :host([readonly]) [part='marker'] {
      opacity: 0.5 !important;
    }

    :host([disabled]) [part='marker'] {
      background: GrayText !important;
    }
  }
`,Xa=[ft,Li("switch"),ch];var $o=class extends Di(E(g(y(m)))){static get is(){return"vaadin-switch"}static get styles(){return Xa}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return p`
      <div class="vaadin-switch-container">
        <div part="switch" aria-hidden="true">
          <div part="marker"></div>
        </div>
        <slot name="input"></slot>
        <div part="label">
          <slot name="label"></slot>
          <div part="required-indicator" @click="${this._onRequiredIndicatorClick}"></div>
        </div>
        <div part="helper-text">
          <slot name="helper"></slot>
        </div>
        <div part="error-message">
          <slot name="error-message"></slot>
        </div>
      </div>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this._tooltipController=new M(this),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}_inputElementChanged(i,e){super._inputElementChanged(i,e),i&&i.setAttribute("role","switch")}};_($o);var Za=o=>class extends Je(Q(o)){static get properties(){return{_hasVaadinItemMixin:{value:!0},selected:{type:Boolean,value:!1,reflectToAttribute:!0,sync:!0},_value:String}}get _activeKeys(){return["Enter"," "]}get value(){return this._value??this.textContent.trim()}set value(e){this._value=e}ready(){super.ready();let e=this.getAttribute("value");e!==null&&(this.value=e),this.__shouldAllowFocusWhenDisabled()&&this.style.setProperty("--_vaadin-item-disabled-pointer-events","auto")}focus(e){this.disabled&&!this.__shouldAllowFocusWhenDisabled()||super.focus(e)}_shouldSetActive(e){return!this.disabled&&!(e.type==="keydown"&&e.defaultPrevented)}_disabledChanged(e){super._disabledChanged(e),e&&(this.selected=!1,this.__shouldAllowFocusWhenDisabled()||this.blur())}_onKeyDown(e){super._onKeyDown(e),this._activeKeys.includes(e.key)&&!e.defaultPrevented&&(e.preventDefault(),this.click())}__shouldAllowFocusWhenDisabled(){return!1}};var Qa=u`
  :host {
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: var(--vaadin-tab-gap, var(--vaadin-gap-s));
    padding: var(--vaadin-tab-padding, var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container));
    cursor: var(--vaadin-clickable-cursor);
    font-size: var(--vaadin-tab-font-size, 1em);
    font-weight: var(--vaadin-tab-font-weight, 500);
    line-height: var(--vaadin-tab-line-height, inherit);
    color: var(--vaadin-tab-text-color, var(--vaadin-text-color-secondary));
    background: var(--vaadin-tab-background, transparent);
    border-radius: var(--vaadin-tab-border-radius, var(--vaadin-radius-m));
    border: var(--vaadin-tab-border-width, 0) solid var(--vaadin-tab-border-color, var(--vaadin-border-color-secondary));
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
    touch-action: manipulation;
    position: relative;
  }

  :host([hidden]) {
    display: none !important;
  }

  :host([orientation='vertical']) {
    justify-content: start;
  }

  :host([selected]) {
    --vaadin-tab-background: var(--vaadin-background-container);
    --vaadin-tab-text-color: var(--vaadin-text-color);
  }

  :host([disabled]) {
    cursor: var(--vaadin-disabled-cursor);
    opacity: 0.5;
  }

  :host(:is([focus-ring], :focus-visible)) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: calc(var(--vaadin-focus-ring-width) * -1);
  }

  slot {
    gap: inherit;
    align-items: inherit;
    justify-content: inherit;
  }

  ::slotted(a) {
    color: inherit !important;
    cursor: inherit !important;
    text-decoration: inherit !important;
    display: flex;
    align-items: inherit;
    justify-content: inherit;
    gap: inherit;
  }

  ::slotted(a)::before {
    content: '';
    position: absolute;
    inset: 0;
  }

  @media (forced-colors: active) {
    :host {
      border: 1px solid Canvas;
    }

    :host([selected]) {
      color: Highlight;
      border-color: Highlight;
    }

    :host([disabled]) {
      color: GrayText;
      opacity: 1;
    }
  }
`;var zo=class extends Za(w(E(g(y(m))))){static get is(){return"vaadin-tab"}static get styles(){return Qa}render(){return p`
      <slot></slot>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this.setAttribute("role","tab"),this._tooltipController=new M(this),this.addController(this._tooltipController)}updated(i){super.updated(i),i.has("selected")&&this.setAttribute("aria-selected",this.selected)}_onKeyUp(i){let e=this.hasAttribute("active");if(super._onKeyUp(i),e){let t=this.querySelector("a");t&&t.click()}}};_(zo);var Ja=u`
  :host {
    display: flex;
    max-width: 100%;
    max-height: 100%;
    position: relative;
    box-sizing: border-box;
    padding: var(--vaadin-tabs-padding);
    background: var(--vaadin-tabs-background);
    border-radius: var(--vaadin-tabs-border-radius);
    border: var(--vaadin-tabs-border-width, 0) solid
      var(--vaadin-tabs-border-color, var(--vaadin-border-color-secondary));
  }

  :host([hidden]) {
    display: none !important;
  }

  :host([orientation='vertical']) {
    flex-direction: column;
  }

  [part='tabs'] {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: var(--vaadin-tabs-gap, var(--vaadin-gap-s));
    animation: enable-smooth-scroll-after-first-render 1s both;
    width: 100%;
    height: 100%;
  }

  :host([overflow]) [part='tabs'] {
    overflow: auto;
  }

  :host([overflow][orientation='horizontal']) [part='tabs'] {
    overscroll-behavior: contain auto;
  }

  :host([overflow][orientation='vertical']) [part='tabs'] {
    overscroll-behavior: auto contain;
  }

  @keyframes enable-smooth-scroll-after-first-render {
    100% {
      scroll-behavior: smooth;
    }
  }

  :host([orientation='horizontal']) [part='tabs'] {
    flex-direction: row;
    scrollbar-width: none;
  }

  /* scrollbar-width is supported in Safari 18.2, use the following for earlier */
  :host([orientation='horizontal']) [part='tabs']::-webkit-scrollbar {
    display: none;
  }

  [part$='button'] {
    position: absolute;
    z-index: 1;
    pointer-events: none;
    opacity: 0;
    cursor: var(--vaadin-clickable-cursor);
    box-sizing: border-box;
    height: 100%;
    padding: var(--vaadin-tab-padding, var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container));
    background: var(--vaadin-background-color);
    display: flex;
    align-items: center;
    justify-content: center;
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
    touch-action: manipulation;
  }

  [part='forward-button'] {
    inset-inline-end: 0;
  }

  :host([overflow~='start']) [part='back-button'],
  :host([overflow~='end']) [part='forward-button'] {
    pointer-events: auto;
    opacity: 1;
  }

  [part$='button']::before {
    content: '';
    display: block;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    background: currentColor;
    mask: var(--_vaadin-icon-chevron-down) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    rotate: 90deg;
  }

  [part='forward-button']::before {
    rotate: -90deg;
  }

  :host(:is([orientation='vertical'], [theme~='hide-scroll-buttons'])) [part$='button'] {
    display: none;
  }

  @media (pointer: coarse) {
    :host(:not([theme~='show-scroll-buttons'])) [part$='button'] {
      display: none;
    }
  }

  :host([dir='rtl']) [part$='button']::before {
    scale: 1 -1;
  }

  @media (forced-colors: active) {
    [part$='button']::before {
      background: CanvasText;
    }
  }
`;var el=o=>class extends se(o){get focused(){return(this._getItems()||[]).find(Z)}get _vertical(){return!0}get _tabNavigation(){return!1}focus(e){let t=this._getFocusableIndex();t>=0&&this._focus(t,e)}_getFocusableIndex(){let e=this._getItems();return Array.isArray(e)?this._getAvailableIndex(e,0,null,t=>!fe(t)):-1}_getItems(){return Array.from(this.children)}_onKeyDown(e){if(super._onKeyDown(e),e.metaKey||e.ctrlKey)return;let{key:t,shiftKey:r}=e,s=this._getItems()||[],n=s.indexOf(this.focused),a,l,c=!this._vertical&&this.getAttribute("dir")==="rtl"?-1:1;this.__isPrevKeyPressed(t,r)?(l=-c,a=n-c):this.__isNextKeyPressed(t,r)?(l=c,a=n+c):t==="Home"?(l=1,a=0):t==="End"&&(l=-1,a=s.length-1),a=this._getAvailableIndex(s,a,l,h=>!fe(h)),!(this._tabNavigation&&t==="Tab"&&(a>n&&e.shiftKey||a<n&&!e.shiftKey||a===n))&&a>=0&&(e.preventDefault(),this._focus(a,{focusVisible:!0,preventScroll:!0},!0))}__isPrevKeyPressed(e,t){return this._vertical?e==="ArrowUp":e==="ArrowLeft"||this._tabNavigation&&e==="Tab"&&t}__isNextKeyPressed(e,t){return this._vertical?e==="ArrowDown":e==="ArrowRight"||this._tabNavigation&&e==="Tab"&&!t}_focus(e,t,r=!1){let s=this._getItems();this._focusItem(s[e],t,r)}_focusItem(e,t){e&&e.focus(t)}_getAvailableIndex(e,t,r,s){let n=e.length,a=t;for(let l=0;typeof a=="number"&&l<n;l+=1,a+=r||1){a<0?a=n-1:a>=n&&(a=0);let d=e[a];if(this._isItemFocusable(d)&&this.__isMatchingItem(d,s))return a}return-1}__isMatchingItem(e,t){return typeof t=="function"?t(e):!0}_isItemFocusable(e){return!e.hasAttribute("disabled")}};var tl=o=>class extends el(o){static get properties(){return{disabled:{type:Boolean,value:!1,reflectToAttribute:!0},selected:{type:Number,reflectToAttribute:!0,notify:!0,sync:!0},orientation:{type:String,reflectToAttribute:!0,value:""},items:{type:Array,readOnly:!0,notify:!0},_searchBuf:{type:String,value:""}}}static get observers(){return["_enhanceItems(items, orientation, selected, disabled)"]}constructor(){super(),this._hasVaadinListMixin=!0}get _isRTL(){return!this._vertical&&this.getAttribute("dir")==="rtl"}get _scrollerElement(){return console.warn(`Please implement the '_scrollerElement' property in <${this.localName}>`),this}get _vertical(){return this.orientation!=="horizontal"}focus(e){this._observer&&this._observer.flush();let t=Array.isArray(this.items)?this.items:[],r=this._getAvailableIndex(t,0,null,s=>s.tabIndex===0&&!fe(s));r>=0?this._focus(r,e):super.focus(e)}ready(){super.ready(),this.addEventListener("click",t=>this._onClick(t));let e=this.shadowRoot.querySelector("slot:not([name])");this._observer=new Y(e,()=>{this._setItems(this._filterItems([...this.children]))})}_getItems(){return this.items}_enhanceItems(e,t,r,s){if(!s&&e){this.setAttribute("aria-orientation",t||"vertical"),e.forEach(a=>T(a,"orientation",t)),this._setFocusable(r<0||!r?0:r);let n=e[r];e.forEach(a=>{a.selected=a===n}),n&&!n.disabled&&this._scrollToItem(r)}}_filterItems(e){return e.filter(t=>t._hasVaadinItemMixin)}_onClick(e){if(e.metaKey||e.shiftKey||e.ctrlKey||e.defaultPrevented)return;let t=this._filterItems(e.composedPath())[0],r;t&&!t.disabled&&(r=this.items.indexOf(t))>=0&&(this.selected=r)}_searchKey(e,t){this._searchReset=S.debounce(this._searchReset,B.after(500),()=>{this._searchBuf=""}),this._searchBuf+=t.toLowerCase(),this.items.some(s=>this.__isMatchingKey(s))||(this._searchBuf=t.toLowerCase());let r=this._searchBuf.length===1?e+1:e;return this._getAvailableIndex(this.items,r,1,s=>this.__isMatchingKey(s)&&getComputedStyle(s).display!=="none")}__isMatchingKey(e){return e.textContent.replace(/[^\p{L}\p{Nd}]/gu,"").toLowerCase().startsWith(this._searchBuf)}_onKeyDown(e){if(e.metaKey||e.ctrlKey)return;let t=e.key,r=this.items.indexOf(this.focused);if(/[\p{L}\p{Nd}]/u.test(t)&&t.length===1){let s=this._searchKey(r,t);s>=0&&this._focus(s);return}super._onKeyDown(e)}_setFocusable(e){e=this._getAvailableIndex(this.items,e,1);let t=this.items[e];this.items.forEach(r=>{r.tabIndex=r===t?0:-1})}_focus(e,t){this.items.forEach((r,s)=>{r.focused=s===e}),this._setFocusable(e),this._scrollToItem(e),super._focus(e,t??{preventScroll:!0})}_scrollToItem(e){let t=this._getItems()[e];t&&t.scrollIntoView({block:"nearest",inline:"nearest"})}_scroll(e){if(this._vertical)this._scrollerElement.scrollTop+=e;else{let t=this.getAttribute("dir")||"ltr",r=ut(this._scrollerElement,t)+e;$n(this._scrollerElement,t,r)}}_isItemFocusable(e){return e.disabled&&e.__shouldAllowFocusWhenDisabled?e.__shouldAllowFocusWhenDisabled():super._isItemFocusable(e)}};var il=o=>class extends Te(tl(o)){static get properties(){return{orientation:{value:"horizontal",type:String,reflectToAttribute:!0,sync:!0},selected:{value:0,type:Number,reflectToAttribute:!0}}}static get observers(){return["__tabsItemsChanged(items)"]}constructor(){super(),this.__itemsResizeObserver=new ResizeObserver(()=>{setTimeout(()=>this._updateOverflow())})}get _scrollOffset(){return this._vertical?this._scrollerElement.offsetHeight:this._scrollerElement.offsetWidth}get _scrollerElement(){return this.$.scroll}get __direction(){return!this._vertical&&this.__isRTL?1:-1}ready(){super.ready(),this._updateOverflow(),this._scrollerElement.addEventListener("scroll",()=>this._updateOverflow()),this.setAttribute("role","tablist")}_onResize(){this._updateOverflow()}__tabsItemsChanged(e){this.__itemsResizeObserver.disconnect(),(e||[]).forEach(t=>{this.__itemsResizeObserver.observe(t)}),this._updateOverflow()}_scrollToItem(e){let t=this.items[e],r=t.getBoundingClientRect(),s=this._scrollerElement.getBoundingClientRect(),n=this._vertical?10:20;if(this._vertical)r.bottom>s.bottom-n&&(this._scrollerElement.scrollTop=t.offsetTop-(s.height-r.height)+n),r.top<s.top+n&&(this._scrollerElement.scrollTop=t.offsetTop-n);else{let a=this.shadowRoot.querySelector('[part="back-button"]').offsetWidth,l=this.shadowRoot.querySelector('[part="forward-button"]').offsetWidth;r.right>s.right-l-n&&(this._scrollerElement.scrollLeft=t.offsetLeft-(s.width-r.width)+l+n),r.left<s.left+a+n&&(this._scrollerElement.scrollLeft=t.offsetLeft-a-n)}}_scrollForward(e){(e===void 0||this.__scrollTimer===void 0)&&this._scroll(this.__direction*(this._scrollOffset/2)*-1)}_scrollBack(e){(e===void 0||this.__scrollTimer===void 0)&&this._scroll(this.__direction*(this._scrollOffset/2))}_startScrollForward(e){e.button===0&&(this._scrollForward(),this.__scrollTimer=setInterval(this._scrollForward.bind(this),300))}_startScrollBack(e){e.button===0&&(this._scrollBack(),this.__scrollTimer=setInterval(this._scrollBack.bind(this),300))}_stopScroll(){clearTimeout(this.__scrollTimer)}_updateOverflow(){let e=this._vertical?this._scrollerElement.scrollTop:ut(this._scrollerElement,this.getAttribute("dir")),t=this._vertical?this._scrollerElement.scrollHeight:this._scrollerElement.scrollWidth,r=Math.floor(e)>1?"start":"";Math.ceil(e)<Math.ceil(t-this._scrollOffset)&&(r+=" end"),this.__direction===1&&(r=r.replace(/start|end/giu,s=>s==="start"?"end":"start")),T(this,"overflow",r.trim())}};var Oo=class extends il(E(w(g(y(m))))){static get is(){return"vaadin-tabs"}static get styles(){return Ja}render(){return p`
      <div
        @pointerdown="${this._startScrollBack}"
        @pointerup="${this._stopScroll}"
        @pointerleave="${this._stopScroll}"
        @pointercancel="${this._stopScroll}"
        @click="${this._scrollBack}"
        part="back-button"
        aria-hidden="true"
      ></div>

      <div id="scroll" part="tabs" tabindex="-1">
        <slot></slot>
      </div>

      <div
        @pointerdown="${this._startScrollForward}"
        @pointerup="${this._stopScroll}"
        @pointerleave="${this._stopScroll}"
        @pointercancel="${this._stopScroll}"
        @click="${this._scrollForward}"
        part="forward-button"
        aria-hidden="true"
      ></div>
    `}};_(Oo);var rl=u`
  :host {
    --_overflow-indicator-height: var(--vaadin-scroller-overflow-indicator-height, 1px);
    --_overflow-indicator-color: var(--vaadin-scroller-overflow-indicator-color, var(--vaadin-border-color-secondary));
    /* Don't let these properties inherit */
    --vaadin-scroller-padding-block: 0px;
    --vaadin-scroller-padding-inline: 0px;
    --vaadin-scroller-overflow-indicator-top-opacity: 0;
    --vaadin-scroller-overflow-indicator-bottom-opacity: 0;
    display: block;
    overflow: auto !important;
    outline: none;
    box-sizing: border-box;
    padding: var(--vaadin-scroller-padding-block) var(--vaadin-scroller-padding-inline);
    contain: paint;
  }

  :host([focus-ring]) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  :host([hidden]) {
    display: none !important;
  }

  :host([scroll-direction='vertical']) {
    overflow-x: hidden !important;
  }

  :host([scroll-direction='horizontal']) {
    overflow-y: hidden !important;
  }

  :host([scroll-direction='none']) {
    overflow: hidden !important;
  }

  :host::before,
  :host::after {
    content: '';
    display: block;
    opacity: 0;
    position: sticky;
    inset: 0 calc(var(--vaadin-scroller-padding-inline) * -1);
    z-index: 9999;
    pointer-events: none;
    box-sizing: border-box;
    height: var(--_overflow-indicator-height);
    margin-inline: calc(var(--vaadin-scroller-padding-inline) * -1);
    background: linear-gradient(
      var(--_overflow-indicator-dir, to bottom),
      var(--_overflow-indicator-color),
      var(--_overflow-indicator-color) 1px,
      transparent
    );
  }

  :host::before {
    top: 0;
    margin-bottom: calc(var(--_overflow-indicator-height) * -1);
    translate: 0 calc(var(--vaadin-scroller-padding-block) * -1);
  }

  :host::after {
    bottom: 0;
    margin-top: calc(var(--_overflow-indicator-height) * -1);
    translate: 0 calc(var(--vaadin-scroller-padding-block) * 1);
    --_overflow-indicator-dir: to top;
  }

  :host([overflow~='top'])::before {
    opacity: var(--vaadin-scroller-overflow-indicator-top-opacity);
  }

  :host([overflow~='bottom'])::after {
    opacity: var(--vaadin-scroller-overflow-indicator-bottom-opacity);
  }

  :host([theme~='overflow-indicator-top'][overflow~='top']),
  :host([theme~='overflow-indicators'][overflow~='top']) {
    --vaadin-scroller-overflow-indicator-top-opacity: 1;
  }

  :host([theme~='overflow-indicators'][overflow~='bottom']),
  :host([theme~='overflow-indicator-bottom'][overflow~='bottom']) {
    --vaadin-scroller-overflow-indicator-bottom-opacity: 1;
  }
`;var ol=o=>class extends Q(o){static get properties(){return{scrollDirection:{type:String,reflectToAttribute:!0},tabindex:{type:Number,value:0,reflectToAttribute:!0}}}_shouldSetFocus(e){return e.target===this}};var Vt=class extends ol(E(w(g(y(m))))){static get is(){return"vaadin-scroller"}static get styles(){return rl}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return p`<slot></slot>`}ready(){super.ready(),this.__overflowController=new ke(this),this.addController(this.__overflowController)}};_(Vt);var Ro=class extends Vt{static get is(){return"vaadin-tabsheet-scroller"}};_(Ro);var sl=[ji,u`
    :host {
      display: flex;
      flex-direction: column;
      border: var(--vaadin-tabsheet-border-width, 1px) solid
        var(--vaadin-tabsheet-border-color, var(--vaadin-border-color-secondary));
      border-radius: var(--vaadin-tabsheet-border-radius, var(--vaadin-radius-l));
      overflow: hidden;
    }

    :host([hidden]) {
      display: none !important;
    }

    [part='tabs-container'] {
      position: relative;
      display: flex;
      align-items: center;
      gap: var(--vaadin-tabsheet-gap, var(--vaadin-gap-s));
      padding: var(--vaadin-tabsheet-padding, var(--vaadin-padding-m));
      box-sizing: border-box;
    }

    ::slotted([slot='tabs']) {
      flex: 1;
      align-self: stretch;
      min-width: 128px;
    }

    ::slotted([hidden]) {
      display: none !important;
    }

    [part='content'] {
      position: relative;
      flex: 1;
      box-sizing: border-box;
      --vaadin-scroller-padding-block: var(--vaadin-tabsheet-padding, var(--vaadin-padding-m));
      --vaadin-scroller-padding-inline: var(--vaadin-tabsheet-padding, var(--vaadin-padding-m));
      --vaadin-scroller-overflow-indicator-top-opacity: 1;
    }

    [part='content'][focus-ring] {
      border-bottom-left-radius: inherit;
      border-bottom-right-radius: inherit;
      outline-offset: calc(var(--vaadin-focus-ring-width) * -1);
    }

    :host([loading]) [part='content'] {
      align-content: center;
    }

    [part='loader'] {
      margin: auto;
    }

    :host([theme~='no-border']) {
      border: 0;
      border-radius: 0;
    }

    :host([theme~='no-padding']) [part='content'] {
      padding: 0 !important;
      --vaadin-scroller-padding-block: 0px !important;
      --vaadin-scroller-padding-inline: 0px !important;
    }
  `];var Lo=class extends O{#e=0;constructor(i){super(i,"tabs"),this.__tabsItemsChangedListener=this.__tabsItemsChangedListener.bind(this),this.__tabsSelectedChangedListener=this.__tabsSelectedChangedListener.bind(this),this.__tabIdObserver=new MutationObserver(e=>{e.forEach(t=>{let r=t.target;i.__linkTabAndPanel(r),r.selected&&i.__togglePanels(r)})})}hostUpdated(){this.host.selected!==this.#e&&(this.#e=void 0)}__tabsItemsChangedListener(){this.__tabIdObserver.disconnect();let i=this.tabs.items||[];i.forEach(e=>{this.__tabIdObserver.observe(e,{attributeFilter:["id"]})}),this.host._setItems(i)}__tabsSelectedChangedListener(){let{selected:i}=this.tabs;i!==this.host.selected&&(this.#e=i,this.host.selected=i)}initCustomNode(i){if(!(i instanceof customElements.get("vaadin-tabs")))throw Error('The "tabs" slot of a <vaadin-tabsheet> must only contain a <vaadin-tabs> element!');this.tabs=i,i.addEventListener("items-changed",this.__tabsItemsChangedListener),i.addEventListener("selected-changed",this.__tabsSelectedChangedListener),this.host.selected!==this.#e?i.selected=this.host.selected:this.__tabsSelectedChangedListener(),this.host.stateTarget=i,this.__tabsItemsChangedListener()}teardownNode(i){this.tabs=null,i.removeEventListener("items-changed",this.__tabsItemsChangedListener),i.removeEventListener("selected-changed",this.__tabsSelectedChangedListener),this.host._setItems([]),this.host.stateTarget=void 0}},nl=o=>class extends Ce(o){static get properties(){return{items:{type:Array,readOnly:!0,notify:!0},selected:{value:0,type:Number,notify:!0},__panels:{type:Array,value:()=>[]}}}static get observers(){return["__itemsOrPanelsChanged(items, __panels)","__selectedTabItemChanged(selected, items, __panels)"]}static get delegateProps(){return["selected","_theme"]}ready(){super.ready(),this.__overflowController=new ke(this,this.shadowRoot.querySelector('[part="content"]')),this.addController(this.__overflowController),this._tabsSlotController=new Lo(this),this.addController(this._tabsSlotController);let i=this.shadowRoot.querySelector("#panel-slot");this.__panelsObserver=new Y(i,({addedNodes:e,removedNodes:t})=>{e.length&&e.forEach(r=>{r.nodeType===Node.ELEMENT_NODE&&r.hidden&&(r.__customHidden=!0)}),t.length&&t.forEach(r=>{r.nodeType===Node.ELEMENT_NODE&&r.hidden&&(r.__customHidden?delete r.__customHidden:r.hidden=!1)}),this.__panels=Array.from(i.assignedNodes({flatten:!0})).filter(r=>r.nodeType===Node.ELEMENT_NODE)})}_delegateProperty(i,e){if(this.stateTarget){if(i==="_theme"){this._delegateAttribute("theme",e);return}super._delegateProperty(i,e)}}__itemsOrPanelsChanged(i,e){i&&i.forEach(t=>{this.__linkTabAndPanel(t,e)})}__selectedTabItemChanged(i,e,t){!e||i===void 0||this.__togglePanels(e[i],t)}__togglePanels(i,e=this.__panels){let t=i?i.id:"",r=e.find(a=>a.getAttribute("tab")===t),s=this.shadowRoot.querySelector('[part="content"]');this.toggleAttribute("loading",!r);let n=e.filter(a=>!a.hidden).length===1;r?s.style.minHeight="":n&&(s.style.minHeight=`${s.offsetHeight}px`),e.forEach(a=>{a.hidden=a!==r})}__linkTabAndPanel(i,e=this.__panels){let t=e.find(r=>r.getAttribute("tab")===i.id);t&&(t.role="tabpanel",t.id||(t.id=`tabsheet-panel-${W()}`),t.setAttribute("aria-labelledby",i.id),i.setAttribute("aria-controls",t.id))}};var Do=class extends nl(w(E(g(y(m))))){static get is(){return"vaadin-tabsheet"}static get styles(){return sl}render(){return p`
      <div part="tabs-container">
        <slot name="prefix"></slot>
        <slot name="tabs"></slot>
        <slot name="suffix"></slot>
      </div>

      <vaadin-tabsheet-scroller part="content">
        <div part="loader"></div>
        <slot id="panel-slot"></slot>
      </vaadin-tabsheet-scroller>
    `}};_(Do);var al=u`
  :host {
    height: auto;
  }

  /* Content stays at the top, keep the default guide height */
  :host::before {
    --_field-input-height: var(--_field-input-default-height);
  }

  [part='input-field'] {
    overflow: auto;
    scroll-padding: var(
      --vaadin-input-field-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
  }

  :host(:is([theme~='label-aside'], [data-form-layout-has-labels-aside])) [part='input-field'] {
    height: 100%;
  }

  ::slotted(textarea) {
    resize: none;
    white-space: pre-wrap;
  }

  [part='input-field'] ::slotted(:not(textarea)),
  [part~='clear-button'] {
    align-self: flex-start;
    position: sticky;
    top: 0;
  }

  [part~='clear-button'] {
    top: min(0px, (24px - 1lh) / -2);
  }

  /* Workaround https://bugzilla.mozilla.org/show_bug.cgi?id=1739079 */
  :host([disabled]) ::slotted(textarea) {
    user-select: none;
  }
`;var Wi=class extends O{constructor(i,e){super(i,"textarea","textarea",{initializer:(t,r)=>{let s=r.getAttribute("value");s&&(t.value=s);let n=r.getAttribute("name");n&&t.setAttribute("name",n),t.id=this.defaultId,typeof e=="function"&&e(t)},useUniqueId:!0})}};var ll=o=>class extends Te(Ri(o)){static get properties(){return{maxlength:{type:Number},minlength:{type:Number},pattern:{type:String},minRows:{type:Number,value:2,observer:"__minRowsChanged"},maxRows:{type:Number}}}static get delegateAttrs(){return[...super.delegateAttrs,"maxlength","minlength","pattern"]}static get constraints(){return[...super.constraints,"maxlength","minlength","pattern"]}static get observers(){return["__updateMinHeight(minRows, inputElement)","__updateMaxHeight(maxRows, inputElement, _inputField)"]}get clearElement(){return this.$.clearButton}_onResize(){this._updateHeight(),this.__scrollPositionUpdated()}_onScroll(){this.__scrollPositionUpdated()}ready(){super.ready(),this.__textAreaController=new Wi(this,e=>{this._setInputElement(e),this._setFocusElement(e),this.stateTarget=e,this.ariaTarget=e}),this.addController(this.__textAreaController),this.addController(new ae(this.inputElement,this._labelController)),this._inputField=this.shadowRoot.querySelector("[part=input-field]"),this._inputField.addEventListener("wheel",e=>{let t=this._inputField.scrollTop;this._inputField.scrollTop+=e.deltaY,t!==this._inputField.scrollTop&&(e.preventDefault(),this.__scrollPositionUpdated())}),this._updateHeight(),this.__scrollPositionUpdated()}__scrollPositionUpdated(){this._inputField.style.setProperty("--_text-area-vertical-scroll-position","0px"),this._inputField.style.setProperty("--_text-area-vertical-scroll-position",`${this._inputField.scrollTop}px`)}_valueChanged(e,t){super._valueChanged(e,t),this._updateHeight()}_updateHeight(){let e=this.inputElement,t=this._inputField;if(!e||!t)return;let r=t.scrollTop,s=parseFloat(e.style.height),n=this.value?this.value.length:0;if(this._oldValueLength>=n){let l=getComputedStyle(t).height,d=getComputedStyle(e).width;t.style.height=l,e.style.maxWidth=d,e.style.alignSelf="flex-start",e.style.height="auto"}this._oldValueLength=n;let a=e.scrollHeight;Math.abs(a-s)<=1?e.style.height=`${s}px`:a>e.clientHeight&&(e.style.height=`${a}px`),e.style.removeProperty("max-width"),e.style.removeProperty("align-self"),t.style.removeProperty("height"),t.scrollTop=r,this.__updateMaxHeight(this.maxRows)}__updateMinHeight(e){this.inputElement&&this.inputElement===this.__textAreaController.defaultNode&&(this.inputElement.rows=Math.max(e,1))}__updateMaxHeight(e){if(!(!this._inputField||!this.inputElement))if(e){let t=getComputedStyle(this.inputElement),r=getComputedStyle(this._inputField),n=parseFloat(t.lineHeight)*e,a=parseFloat(t.paddingTop)+parseFloat(t.paddingBottom)+parseFloat(t.marginTop)+parseFloat(t.marginBottom)+parseFloat(r.borderTopWidth)+parseFloat(r.borderBottomWidth)+parseFloat(r.paddingTop)+parseFloat(r.paddingBottom),l=Math.ceil(n+a);this._inputField.style.setProperty("max-height",`${l}px`)}else this._inputField.style.removeProperty("max-height")}__minRowsChanged(e){e<1&&console.warn("<vaadin-text-area> minRows must be at least 1.")}scrollToStart(){this._inputField.scrollTop=0}scrollToEnd(){this._inputField.scrollTop=this._inputField.scrollHeight}checkValidity(){if(!super.checkValidity())return!1;if(!this.pattern||!this.inputElement.value)return!0;try{let e=this.inputElement.value.match(this.pattern);return e?e[0]===e.input:!1}catch{return!0}}};var Fo=class extends ll(w(E(g(y(m))))){static get is(){return"vaadin-text-area"}static get styles(){return[mt,al]}render(){return p`
      <div class="vaadin-text-area-container">
        <div part="label">
          <slot name="label"></slot>
          <span part="required-indicator" aria-hidden="true" @click="${this.focus}"></span>
        </div>

        <vaadin-input-container
          part="input-field"
          .readonly="${this.readonly}"
          .disabled="${this.disabled}"
          .invalid="${this.invalid}"
          theme="${k(this._theme)}"
          @scroll="${this._onScroll}"
        >
          <slot name="prefix" slot="prefix"></slot>
          <slot name="textarea"></slot>
          <slot name="suffix" slot="suffix"></slot>
          <div id="clearButton" part="field-button clear-button" slot="suffix" aria-hidden="true"></div>
        </vaadin-input-container>

        <div part="helper-text">
          <slot name="helper"></slot>
        </div>

        <div part="error-message">
          <slot name="error-message"></slot>
        </div>

        <slot name="tooltip"></slot>
      </div>
    `}ready(){super.ready(),this._tooltipController=new M(this),this._tooltipController.setPosition("top"),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}};_(Fo);window.UnifiedLit=Object.freeze({LitElement:m,html:p,nothing:x,render:U,repeat:Ie,styleMap:zt});var dl=document.createElement("template");dl.innerHTML='<svg><defs><g id="vaadin:angle-down"><path d="M13 4v2l-5 5-5-5v-2l5 5z"></path></g><g id="vaadin:angle-up"><path d="M3 12v-2l5-5 5 5v2l-5-5z"></path></g><g id="vaadin:arrow-left"><path d="M7.4 12.5l-3.6-3.5h12.2v-2h-12.2l3.6-3.5-1.5-1.4-5.9 5.9 5.9 5.9z"></path></g><g id="vaadin:copy-o"><path d="M13 3h-3l-3-3h-7v13h6v3h10v-10l-3-3zM7 1l2 2h-2v-2zM1 12v-11h5v3h3v8h-8zM15 15h-8v-2h3v-9h2v3h3v8zM13 6v-2l2 2h-2z"></path></g><g id="vaadin:folder-open-o"><path d="M14 6v-2h-7l-1-2h-4l-1 2h-1v11h14l2-9h-2zM14.9 7l-1.6 7-11.9-0.1 2.3-6.9h11.2zM1 5h0.6l1-2h2.6l1.2 2h6.6v1h-10l-2 5.9v-6.9z"></path></g><g id="vaadin:lightbulb"><path d="M8 0c-2.761 0-5 2.239-5 5 0.013 1.672 0.878 3.138 2.182 3.989l0.818 2.011c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5h0.41c0.342 0.55 0.915 0.929 1.581 0.999 0.684-0.071 1.258-0.449 1.594-0.99l0.415-0.009c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5l0.8-2c1.322-0.862 2.187-2.328 2.2-3.998 0-2.763-2.239-5.002-5-5.002zM10.25 8.21l-0.25 0.17-0.11 0.29-0.89 2.14c-0.042 0.111-0.147 0.189-0.27 0.19h-1.51c-0.103-0.020-0.186-0.093-0.219-0.188l-0.871-2.142-0.13-0.29-0.25-0.18c-1.045-0.7-1.729-1.868-1.75-3.197-0-2.212 1.791-4.003 4-4.003s4 1.791 4 4c-0.017 1.336-0.702 2.509-1.736 3.201z"></path><path d="M10.29 3c-0.574-0.612-1.387-0.995-2.289-1l-0.001 1c0.585 0.002 1.115 0.238 1.5 0.62 0.278 0.386 0.459 0.858 0.499 1.37l1.001 0.009c-0.045-0.756-0.305-1.443-0.718-2.011z"></path></g><g id="vaadin:play"><path d="M2 1v14l12-7z"></path></g><g id="vaadin:search"><path d="M15.7 14.3l-4.2-4.2c-0.2-0.2-0.5-0.3-0.8-0.3 0.8-1 1.3-2.4 1.3-3.8 0-3.3-2.7-6-6-6s-6 2.7-6 6 2.7 6 6 6c1.4 0 2.8-0.5 3.8-1.4 0 0.3 0 0.6 0.3 0.8l4.2 4.2c0.2 0.2 0.5 0.3 0.7 0.3s0.5-0.1 0.7-0.3c0.4-0.3 0.4-0.9 0-1.3zM6 10.5c-2.5 0-4.5-2-4.5-4.5s2-4.5 4.5-4.5 4.5 2 4.5 4.5-2 4.5-4.5 4.5z"></path></g></defs></svg>';Bt.register("vaadin",16,dl);})();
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
@vaadin/component-base/src/unique-id-utils.js:
@vaadin/component-base/src/slot-controller.js:
@vaadin/a11y-base/src/styles/sr-only-styles.js:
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
@vaadin/field-base/src/styles/checkable-base-styles.js:
@vaadin/field-base/src/checked-mixin.js:
@vaadin/a11y-base/src/focus-restoration-controller.js:
@vaadin/multi-select-combo-box/src/styles/vaadin-multi-select-combo-box-chip-base-styles.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-chip.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-container.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-item.js:
@vaadin/multi-select-combo-box/src/styles/vaadin-multi-select-combo-box-overlay-base-styles.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-overlay.js:
@vaadin/multi-select-combo-box/src/styles/vaadin-multi-select-combo-box-scroller-base-styles.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-scroller.js:
@vaadin/multi-select-combo-box/src/styles/vaadin-multi-select-combo-box-select-all-button-base-styles.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-select-all-button.js:
@vaadin/multi-select-combo-box/src/styles/vaadin-multi-select-combo-box-base-styles.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-highlight-mixin.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-select-all-mixin.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box-mixin.js:
@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js:
@vaadin/text-area/src/styles/vaadin-text-area-base-styles.js:
@vaadin/field-base/src/text-area-controller.js:
@vaadin/text-area/src/vaadin-text-area-mixin.js:
@vaadin/text-area/src/vaadin-text-area.js:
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
@vaadin/confirm-dialog/src/styles/vaadin-confirm-dialog-overlay-base-styles.js:
@vaadin/confirm-dialog/src/vaadin-confirm-dialog-overlay.js:
@vaadin/confirm-dialog/src/vaadin-confirm-dialog-mixin.js:
@vaadin/confirm-dialog/src/vaadin-confirm-dialog.js:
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
@vaadin/component-base/src/overlay-class-mixin.js:
  (**
   * @license
   * Copyright (c) 2023 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/component-base/src/css-utils.js:
@vaadin/component-base/src/i18n-mixin.js:
@vaadin/details/src/styles/vaadin-details-summary-base-styles.js:
@vaadin/component-base/src/styles/loader-styles.js:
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
@vaadin/checkbox/src/styles/vaadin-checkbox-base-styles.js:
@vaadin/checkbox/src/vaadin-checkbox-mixin.js:
@vaadin/checkbox/src/vaadin-checkbox.js:
@vaadin/overlay/src/vaadin-overlay-focus-mixin.js:
@vaadin/overlay/src/vaadin-overlay-stack-mixin.js:
@vaadin/overlay/src/vaadin-overlay-mixin.js:
@vaadin/overlay/src/styles/vaadin-overlay-animation-base-styles.js:
@vaadin/overlay/src/styles/vaadin-overlay-base-styles.js:
@vaadin/dialog/src/styles/vaadin-dialog-overlay-base-styles.js:
@vaadin/dialog/src/vaadin-dialog-size-mixin.js:
@vaadin/item/src/styles/vaadin-item-base-styles.js:
@vaadin/overlay/src/vaadin-overlay-position-mixin.js:
@vaadin/notification/src/styles/vaadin-notification-card-base-styles.js:
@vaadin/notification/src/styles/vaadin-notification-container-base-styles.js:
@vaadin/notification/src/vaadin-notification-mixin.js:
@vaadin/notification/src/vaadin-notification.js:
@vaadin/item/src/vaadin-item-mixin.js:
@vaadin/tabs/src/styles/vaadin-tab-base-styles.js:
@vaadin/tabs/src/vaadin-tab.js:
@vaadin/tabs/src/styles/vaadin-tabs-base-styles.js:
@vaadin/a11y-base/src/list-mixin.js:
@vaadin/tabs/src/vaadin-tabs-mixin.js:
@vaadin/tabs/src/vaadin-tabs.js:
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
@vaadin/component-base/src/event-utils.js:
@vaadin/switch/src/styles/vaadin-switch-base-styles.js:
@vaadin/switch/src/vaadin-switch.js:
  (**
   * @license
   * Copyright (c) 2026 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/component-base/src/tooltip-controller.js:
@vaadin/component-base/src/slot-child-observe-controller.js:
@vaadin/a11y-base/src/announce.js:
@vaadin/a11y-base/src/keyboard-direction-mixin.js:
@vaadin/tabsheet/src/vaadin-tabsheet-scroller.js:
@vaadin/tabsheet/src/styles/vaadin-tabsheet-base-styles.js:
@vaadin/tabsheet/src/vaadin-tabsheet-mixin.js:
@vaadin/tabsheet/src/vaadin-tabsheet.js:
  (**
   * @license
   * Copyright (c) 2022 - 2026 Vaadin Ltd.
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
@vaadin/grid/src/directives/cell-content-directive.js:
@vaadin/grid/src/vaadin-grid-header-footer-rendering-mixin.js:
@vaadin/grid/src/vaadin-grid-a11y-mixin.js:
@vaadin/grid/src/vaadin-grid-active-item-mixin.js:
@vaadin/grid/src/vaadin-grid-array-data-provider-mixin.js:
@vaadin/grid/src/directives/body-cell-directive.js:
@vaadin/grid/src/directives/body-row-directive.js:
@vaadin/grid/src/directives/details-cell-directive.js:
@vaadin/grid/src/directives/sizer-cell-directive.js:
@vaadin/grid/src/vaadin-grid-body-rendering-mixin.js:
@vaadin/grid/src/vaadin-grid-column-auto-width-mixin.js:
@vaadin/grid/src/vaadin-grid-column-reordering-mixin.js:
@vaadin/grid/src/vaadin-grid-column-resizing-mixin.js:
@vaadin/grid/src/vaadin-grid-data-provider-mixin.js:
@vaadin/grid/src/vaadin-grid-drag-and-drop-mixin.js:
@vaadin/grid/src/vaadin-grid-dynamic-columns-mixin.js:
@vaadin/grid/src/vaadin-grid-event-context-mixin.js:
@vaadin/grid/src/vaadin-grid-filter-mixin.js:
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
lit-html/directives/ref.js:
lit-html/directives/template-content.js:
  (**
   * @license
   * Copyright 2020 Google LLC
   * SPDX-License-Identifier: BSD-3-Clause
   *)

@vaadin/overlay/src/vaadin-overlay-utils.js:
  (**
   * @license
   * Copyright (c) 2024 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/combo-box/src/styles/vaadin-combo-box-item-base-styles.js:
@vaadin/combo-box/src/vaadin-combo-box-item-mixin.js:
@vaadin/combo-box/src/vaadin-combo-box-overlay-mixin.js:
@vaadin/combo-box/src/styles/vaadin-combo-box-overlay-base-styles.js:
@vaadin/combo-box/src/vaadin-combo-box-placeholder.js:
@vaadin/combo-box/src/vaadin-combo-box-scroller-mixin.js:
@vaadin/combo-box/src/styles/vaadin-combo-box-scroller-base-styles.js:
@vaadin/combo-box/src/styles/vaadin-combo-box-base-styles.js:
@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin.js:
@vaadin/combo-box/src/vaadin-combo-box-focus-index-mixin.js:
@vaadin/combo-box/src/vaadin-combo-box-highlight-mixin.js:
@vaadin/combo-box/src/vaadin-combo-box-base-mixin.js:
@vaadin/combo-box/src/vaadin-combo-box-items-mixin.js:
  (**
   * @license
   * Copyright (c) 2015 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)

@vaadin/scroller/src/styles/vaadin-scroller-base-styles.js:
@vaadin/scroller/src/vaadin-scroller-mixin.js:
@vaadin/scroller/src/vaadin-scroller.js:
  (**
   * @license
   * Copyright (c) 2020 - 2026 Vaadin Ltd.
   * This program is available under Apache License Version 2.0, available at https://vaadin.com/license/
   *)
*/
