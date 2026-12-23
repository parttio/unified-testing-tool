/* Vaadin web components 25.4.1 for the Unified Report: unified-test-api/report-bundle */
(()=>{var _t=r=>r.test(navigator.userAgent),_i=r=>r.test(navigator.platform),En=r=>r.test(navigator.vendor),Ye=_t(/Android/u),mi=_t(/Chrome/u)&&En(/Google Inc/u),_l=_t(/Firefox/u),Tn=_i(/^iPad/u)||_i(/^Mac/u)&&navigator.maxTouchPoints>1,An=_i(/^iPhone/u),pe=An||Tn,oe=_t(/^((?!chrome|android).)*safari/iu),Ae=(()=>{try{return document.createEvent("TouchEvent"),!0}catch{return!1}})();function Vr(){if(pe){let r=window.innerHeight,e=window.innerWidth>r,i=document.documentElement.clientHeight;e&&i>r?document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom",`${i-r}px`):document.documentElement.style.setProperty("--vaadin-viewport-offset-bottom","")}}Vr();window.addEventListener("resize",Vr);var mt=globalThis,gt=mt.ShadowRoot&&(mt.ShadyCSS===void 0||mt.ShadyCSS.nativeShadow)&&"adoptedStyleSheets"in Document.prototype&&"replace"in CSSStyleSheet.prototype,gi=Symbol(),jr=new WeakMap,Ie=class{constructor(t,e,i){if(this._$cssResult$=!0,i!==gi)throw Error("CSSResult is not constructable. Use `unsafeCSS` or `css` instead.");this.cssText=t,this.t=e}get styleSheet(){let t=this.o,e=this.t;if(gt&&t===void 0){let i=e!==void 0&&e.length===1;i&&(t=jr.get(e)),t===void 0&&((this.o=t=new CSSStyleSheet).replaceSync(this.cssText),i&&jr.set(e,t))}return t}toString(){return this.cssText}},D=r=>new Ie(typeof r=="string"?r:r+"",void 0,gi),v=(r,...t)=>{let e=r.length===1?r[0]:t.reduce((i,s,o)=>i+(n=>{if(n._$cssResult$===!0)return n.cssText;if(typeof n=="number")return n;throw Error("Value passed to 'css' function must be a 'css' function result: "+n+". Use 'unsafeCSS' to pass non-literal values, but take care to ensure page security.")})(s)+r[o+1],r[0]);return new Ie(e,r,gi)},vt=(r,t)=>{if(gt)r.adoptedStyleSheets=t.map(e=>e instanceof CSSStyleSheet?e:e.styleSheet);else for(let e of t){let i=document.createElement("style"),s=mt.litNonce;s!==void 0&&i.setAttribute("nonce",s),i.textContent=e.cssText,r.appendChild(i)}},vi=gt?r=>r:r=>r instanceof CSSStyleSheet?(t=>{let e="";for(let i of t.cssRules)e+=i.cssText;return D(e)})(r):r;var{is:In,defineProperty:kn,getOwnPropertyDescriptor:$n,getOwnPropertyNames:Mn,getOwnPropertySymbols:zn,getPrototypeOf:Pn}=Object,bt=globalThis,Ur=bt.trustedTypes,Rn=Ur?Ur.emptyScript:"",On=bt.reactiveElementPolyfillSupport,Ze=(r,t)=>r,bi={toAttribute(r,t){switch(t){case Boolean:r=r?Rn:null;break;case Object:case Array:r=r==null?r:JSON.stringify(r)}return r},fromAttribute(r,t){let e=r;switch(t){case Boolean:e=r!==null;break;case Number:e=r===null?null:Number(r);break;case Object:case Array:try{e=JSON.parse(r)}catch{e=null}}return e}},yt=(r,t)=>!In(r,t),Wr={attribute:!0,type:String,converter:bi,reflect:!1,useDefault:!1,hasChanged:yt};Symbol.metadata??=Symbol("metadata"),bt.litPropertyMetadata??=new WeakMap;var Y=class extends HTMLElement{static addInitializer(t){this._$Ei(),(this.l??=[]).push(t)}static get observedAttributes(){return this.finalize(),this._$Eh&&[...this._$Eh.keys()]}static createProperty(t,e=Wr){if(e.state&&(e.attribute=!1),this._$Ei(),this.prototype.hasOwnProperty(t)&&((e=Object.create(e)).wrapped=!0),this.elementProperties.set(t,e),!e.noAccessor){let i=Symbol(),s=this.getPropertyDescriptor(t,i,e);s!==void 0&&kn(this.prototype,t,s)}}static getPropertyDescriptor(t,e,i){let{get:s,set:o}=$n(this.prototype,t)??{get(){return this[e]},set(n){this[e]=n}};return{get:s,set(n){let l=s?.call(this);o?.call(this,n),this.requestUpdate(t,l,i)},configurable:!0,enumerable:!0}}static getPropertyOptions(t){return this.elementProperties.get(t)??Wr}static _$Ei(){if(this.hasOwnProperty(Ze("elementProperties")))return;let t=Pn(this);t.finalize(),t.l!==void 0&&(this.l=[...t.l]),this.elementProperties=new Map(t.elementProperties)}static finalize(){if(this.hasOwnProperty(Ze("finalized")))return;if(this.finalized=!0,this._$Ei(),this.hasOwnProperty(Ze("properties"))){let e=this.properties,i=[...Mn(e),...zn(e)];for(let s of i)this.createProperty(s,e[s])}let t=this[Symbol.metadata];if(t!==null){let e=litPropertyMetadata.get(t);if(e!==void 0)for(let[i,s]of e)this.elementProperties.set(i,s)}this._$Eh=new Map;for(let[e,i]of this.elementProperties){let s=this._$Eu(e,i);s!==void 0&&this._$Eh.set(s,e)}this.elementStyles=this.finalizeStyles(this.styles)}static finalizeStyles(t){let e=[];if(Array.isArray(t)){let i=new Set(t.flat(1/0).reverse());for(let s of i)e.unshift(vi(s))}else t!==void 0&&e.push(vi(t));return e}static _$Eu(t,e){let i=e.attribute;return i===!1?void 0:typeof i=="string"?i:typeof t=="string"?t.toLowerCase():void 0}constructor(){super(),this._$Ep=void 0,this.isUpdatePending=!1,this.hasUpdated=!1,this._$Em=null,this._$Ev()}_$Ev(){this._$ES=new Promise(t=>this.enableUpdating=t),this._$AL=new Map,this._$E_(),this.requestUpdate(),this.constructor.l?.forEach(t=>t(this))}addController(t){(this._$EO??=new Set).add(t),this.renderRoot!==void 0&&this.isConnected&&t.hostConnected?.()}removeController(t){this._$EO?.delete(t)}_$E_(){let t=new Map,e=this.constructor.elementProperties;for(let i of e.keys())this.hasOwnProperty(i)&&(t.set(i,this[i]),delete this[i]);t.size>0&&(this._$Ep=t)}createRenderRoot(){let t=this.shadowRoot??this.attachShadow(this.constructor.shadowRootOptions);return vt(t,this.constructor.elementStyles),t}connectedCallback(){this.renderRoot??=this.createRenderRoot(),this.enableUpdating(!0),this._$EO?.forEach(t=>t.hostConnected?.())}enableUpdating(t){}disconnectedCallback(){this._$EO?.forEach(t=>t.hostDisconnected?.())}attributeChangedCallback(t,e,i){this._$AK(t,i)}_$ET(t,e){let i=this.constructor.elementProperties.get(t),s=this.constructor._$Eu(t,i);if(s!==void 0&&i.reflect===!0){let o=(i.converter?.toAttribute!==void 0?i.converter:bi).toAttribute(e,i.type);this._$Em=t,o==null?this.removeAttribute(s):this.setAttribute(s,o),this._$Em=null}}_$AK(t,e){let i=this.constructor,s=i._$Eh.get(t);if(s!==void 0&&this._$Em!==s){let o=i.getPropertyOptions(s),n=typeof o.converter=="function"?{fromAttribute:o.converter}:o.converter?.fromAttribute!==void 0?o.converter:bi;this._$Em=s;let l=n.fromAttribute(e,o.type);this[s]=l??this._$Ej?.get(s)??l,this._$Em=null}}requestUpdate(t,e,i,s=!1,o){if(t!==void 0){let n=this.constructor;if(s===!1&&(o=this[t]),i??=n.getPropertyOptions(t),!((i.hasChanged??yt)(o,e)||i.useDefault&&i.reflect&&o===this._$Ej?.get(t)&&!this.hasAttribute(n._$Eu(t,i))))return;this.C(t,e,i)}this.isUpdatePending===!1&&(this._$ES=this._$EP())}C(t,e,{useDefault:i,reflect:s,wrapped:o},n){i&&!(this._$Ej??=new Map).has(t)&&(this._$Ej.set(t,n??e??this[t]),o!==!0||n!==void 0)||(this._$AL.has(t)||(this.hasUpdated||i||(e=void 0),this._$AL.set(t,e)),s===!0&&this._$Em!==t&&(this._$Eq??=new Set).add(t))}async _$EP(){this.isUpdatePending=!0;try{await this._$ES}catch(e){Promise.reject(e)}let t=this.scheduleUpdate();return t!=null&&await t,!this.isUpdatePending}scheduleUpdate(){return this.performUpdate()}performUpdate(){if(!this.isUpdatePending)return;if(!this.hasUpdated){if(this.renderRoot??=this.createRenderRoot(),this._$Ep){for(let[s,o]of this._$Ep)this[s]=o;this._$Ep=void 0}let i=this.constructor.elementProperties;if(i.size>0)for(let[s,o]of i){let{wrapped:n}=o,l=this[s];n!==!0||this._$AL.has(s)||l===void 0||this.C(s,void 0,o,l)}}let t=!1,e=this._$AL;try{t=this.shouldUpdate(e),t?(this.willUpdate(e),this._$EO?.forEach(i=>i.hostUpdate?.()),this.update(e)):this._$EM()}catch(i){throw t=!1,this._$EM(),i}t&&this._$AE(e)}willUpdate(t){}_$AE(t){this._$EO?.forEach(e=>e.hostUpdated?.()),this.hasUpdated||(this.hasUpdated=!0,this.firstUpdated(t)),this.updated(t)}_$EM(){this._$AL=new Map,this.isUpdatePending=!1}get updateComplete(){return this.getUpdateComplete()}getUpdateComplete(){return this._$ES}shouldUpdate(t){return!0}update(t){this._$Eq&&=this._$Eq.forEach(e=>this._$ET(e,this[e])),this._$EM()}updated(t){}firstUpdated(t){}};Y.elementStyles=[],Y.shadowRootOptions={mode:"open"},Y[Ze("elementProperties")]=new Map,Y[Ze("finalized")]=new Map,On?.({ReactiveElement:Y}),(bt.reactiveElementVersions??=[]).push("2.1.2");var xi=globalThis,qr=r=>r,xt=xi.trustedTypes,Gr=xt?xt.createPolicy("lit-html",{createHTML:r=>r}):void 0,wi="$lit$",Z=`lit$${Math.random().toFixed(9).slice(2)}$`,Ci="?"+Z,Dn=`<${Ci}>`,me=document,Je=()=>me.createComment(""),et=r=>r===null||typeof r!="object"&&typeof r!="function",Si=Array.isArray,Jr=r=>Si(r)||typeof r?.[Symbol.iterator]=="function",yi=`[ 	
\f\r]`,Qe=/<(?:(!--|\/[^a-zA-Z])|(\/?[a-zA-Z][^>\s]*)|(\/?$))/g,Kr=/-->/g,Xr=/>/g,fe=RegExp(`>|${yi}(?:([^\\s"'>=/]+)(${yi}*=${yi}*(?:[^ 	
\f\r"'\`<>=]|("|')|))|$)`,"g"),Yr=/'/g,Zr=/"/g,es=/^(?:script|style|textarea|title)$/i,Ei=r=>(t,...e)=>({_$litType$:r,strings:t,values:e}),m=Ei(1),At=Ei(2),Cl=Ei(3),A=Symbol.for("lit-noChange"),p=Symbol.for("lit-nothing"),Qr=new WeakMap,_e=me.createTreeWalker(me,129);function ts(r,t){if(!Si(r)||!r.hasOwnProperty("raw"))throw Error("invalid template strings array");return Gr!==void 0?Gr.createHTML(t):t}var is=(r,t)=>{let e=r.length-1,i=[],s,o=t===2?"<svg>":t===3?"<math>":"",n=Qe;for(let l=0;l<e;l++){let a=r[l],d,c,h=-1,u=0;for(;u<a.length&&(n.lastIndex=u,c=n.exec(a),c!==null);)u=n.lastIndex,n===Qe?c[1]==="!--"?n=Kr:c[1]!==void 0?n=Xr:c[2]!==void 0?(es.test(c[2])&&(s=RegExp("</"+c[2],"g")),n=fe):c[3]!==void 0&&(n=fe):n===fe?c[0]===">"?(n=s??Qe,h=-1):c[1]===void 0?h=-2:(h=n.lastIndex-c[2].length,d=c[1],n=c[3]===void 0?fe:c[3]==='"'?Zr:Yr):n===Zr||n===Yr?n=fe:n===Kr||n===Xr?n=Qe:(n=fe,s=void 0);let f=n===fe&&r[l+1].startsWith("/>")?" ":"";o+=n===Qe?a+Dn:h>=0?(i.push(d),a.slice(0,h)+wi+a.slice(h)+Z+f):a+Z+(h===-2?l:f)}return[ts(r,o+(r[e]||"<?>")+(t===2?"</svg>":t===3?"</math>":"")),i]},tt=class r{constructor({strings:t,_$litType$:e},i){let s;this.parts=[];let o=0,n=0,l=t.length-1,a=this.parts,[d,c]=is(t,e);if(this.el=r.createElement(d,i),_e.currentNode=this.el.content,e===2||e===3){let h=this.el.content.firstChild;h.replaceWith(...h.childNodes)}for(;(s=_e.nextNode())!==null&&a.length<l;){if(s.nodeType===1){if(s.hasAttributes())for(let h of s.getAttributeNames())if(h.endsWith(wi)){let u=c[n++],f=s.getAttribute(h).split(Z),_=/([.?@])?(.*)/.exec(u);a.push({type:1,index:o,name:_[2],strings:f,ctor:_[1]==="."?Ct:_[1]==="?"?St:_[1]==="@"?Et:ve}),s.removeAttribute(h)}else h.startsWith(Z)&&(a.push({type:6,index:o}),s.removeAttribute(h));if(es.test(s.tagName)){let h=s.textContent.split(Z),u=h.length-1;if(u>0){s.textContent=xt?xt.emptyScript:"";for(let f=0;f<u;f++)s.append(h[f],Je()),_e.nextNode(),a.push({type:2,index:++o});s.append(h[u],Je())}}}else if(s.nodeType===8)if(s.data===Ci)a.push({type:2,index:o});else{let h=-1;for(;(h=s.data.indexOf(Z,h+1))!==-1;)a.push({type:7,index:o}),h+=Z.length-1}o++}}static createElement(t,e){let i=me.createElement("template");return i.innerHTML=t,i}};function ge(r,t,e=r,i){if(t===A)return t;let s=i!==void 0?e._$Co?.[i]:e._$Cl,o=et(t)?void 0:t._$litDirective$;return s?.constructor!==o&&(s?._$AO?.(!1),o===void 0?s=void 0:(s=new o(r),s._$AT(r,e,i)),i!==void 0?(e._$Co??=[])[i]=s:e._$Cl=s),s!==void 0&&(t=ge(r,s._$AS(r,t.values),s,i)),t}var wt=class{constructor(t,e){this._$AV=[],this._$AN=void 0,this._$AD=t,this._$AM=e}get parentNode(){return this._$AM.parentNode}get _$AU(){return this._$AM._$AU}u(t){let{el:{content:e},parts:i}=this._$AD,s=(t?.creationScope??me).importNode(e,!0);_e.currentNode=s;let o=_e.nextNode(),n=0,l=0,a=i[0];for(;a!==void 0;){if(n===a.index){let d;a.type===2?d=new ke(o,o.nextSibling,this,t):a.type===1?d=new a.ctor(o,a.name,a.strings,this,t):a.type===6&&(d=new Tt(o,this,t)),this._$AV.push(d),a=i[++l]}n!==a?.index&&(o=_e.nextNode(),n++)}return _e.currentNode=me,s}p(t){let e=0;for(let i of this._$AV)i!==void 0&&(i.strings!==void 0?(i._$AI(t,i,e),e+=i.strings.length-2):i._$AI(t[e])),e++}},ke=class r{get _$AU(){return this._$AM?._$AU??this._$Cv}constructor(t,e,i,s){this.type=2,this._$AH=p,this._$AN=void 0,this._$AA=t,this._$AB=e,this._$AM=i,this.options=s,this._$Cv=s?.isConnected??!0}get parentNode(){let t=this._$AA.parentNode,e=this._$AM;return e!==void 0&&t?.nodeType===11&&(t=e.parentNode),t}get startNode(){return this._$AA}get endNode(){return this._$AB}_$AI(t,e=this){t=ge(this,t,e),et(t)?t===p||t==null||t===""?(this._$AH!==p&&this._$AR(),this._$AH=p):t!==this._$AH&&t!==A&&this._(t):t._$litType$!==void 0?this.$(t):t.nodeType!==void 0?this.T(t):Jr(t)?this.k(t):this._(t)}O(t){return this._$AA.parentNode.insertBefore(t,this._$AB)}T(t){this._$AH!==t&&(this._$AR(),this._$AH=this.O(t))}_(t){this._$AH!==p&&et(this._$AH)?this._$AA.nextSibling.data=t:this.T(me.createTextNode(t)),this._$AH=t}$(t){let{values:e,_$litType$:i}=t,s=typeof i=="number"?this._$AC(t):(i.el===void 0&&(i.el=tt.createElement(ts(i.h,i.h[0]),this.options)),i);if(this._$AH?._$AD===s)this._$AH.p(e);else{let o=new wt(s,this),n=o.u(this.options);o.p(e),this.T(n),this._$AH=o}}_$AC(t){let e=Qr.get(t.strings);return e===void 0&&Qr.set(t.strings,e=new tt(t)),e}k(t){Si(this._$AH)||(this._$AH=[],this._$AR());let e=this._$AH,i,s=0;for(let o of t)s===e.length?e.push(i=new r(this.O(Je()),this.O(Je()),this,this.options)):i=e[s],i._$AI(o),s++;s<e.length&&(this._$AR(i&&i._$AB.nextSibling,s),e.length=s)}_$AR(t=this._$AA.nextSibling,e){for(this._$AP?.(!1,!0,e);t!==this._$AB;){let i=qr(t).nextSibling;qr(t).remove(),t=i}}setConnected(t){this._$AM===void 0&&(this._$Cv=t,this._$AP?.(t))}},ve=class{get tagName(){return this.element.tagName}get _$AU(){return this._$AM._$AU}constructor(t,e,i,s,o){this.type=1,this._$AH=p,this._$AN=void 0,this.element=t,this.name=e,this._$AM=s,this.options=o,i.length>2||i[0]!==""||i[1]!==""?(this._$AH=Array(i.length-1).fill(new String),this.strings=i):this._$AH=p}_$AI(t,e=this,i,s){let o=this.strings,n=!1;if(o===void 0)t=ge(this,t,e,0),n=!et(t)||t!==this._$AH&&t!==A,n&&(this._$AH=t);else{let l=t,a,d;for(t=o[0],a=0;a<o.length-1;a++)d=ge(this,l[i+a],e,a),d===A&&(d=this._$AH[a]),n||=!et(d)||d!==this._$AH[a],d===p?t=p:t!==p&&(t+=(d??"")+o[a+1]),this._$AH[a]=d}n&&!s&&this.j(t)}j(t){t===p?this.element.removeAttribute(this.name):this.element.setAttribute(this.name,t??"")}},Ct=class extends ve{constructor(){super(...arguments),this.type=3}j(t){this.element[this.name]=t===p?void 0:t}},St=class extends ve{constructor(){super(...arguments),this.type=4}j(t){this.element.toggleAttribute(this.name,!!t&&t!==p)}},Et=class extends ve{constructor(t,e,i,s,o){super(t,e,i,s,o),this.type=5}_$AI(t,e=this){if((t=ge(this,t,e,0)??p)===A)return;let i=this._$AH,s=t===p&&i!==p||t.capture!==i.capture||t.once!==i.once||t.passive!==i.passive,o=t!==p&&(i===p||s);s&&this.element.removeEventListener(this.name,this,i),o&&this.element.addEventListener(this.name,this,t),this._$AH=t}handleEvent(t){typeof this._$AH=="function"?this._$AH.call(this.options?.host??this.element,t):this._$AH.handleEvent(t)}},Tt=class{constructor(t,e,i){this.element=t,this.type=6,this._$AN=void 0,this._$AM=e,this.options=i}get _$AU(){return this._$AM._$AU}_$AI(t){ge(this,t)}},rs={M:wi,P:Z,A:Ci,C:1,L:is,R:wt,D:Jr,V:ge,I:ke,H:ve,N:St,U:Et,B:Ct,F:Tt},Ln=xi.litHtmlPolyfillSupport;Ln?.(tt,ke),(xi.litHtmlVersions??=[]).push("3.3.3");var W=(r,t,e)=>{let i=e?.renderBefore??t,s=i._$litPart$;if(s===void 0){let o=e?.renderBefore??null;i._$litPart$=s=new ke(t.insertBefore(Je(),o),o,void 0,e??{})}return s._$AI(r),s};var Ti=globalThis,y=class extends Y{constructor(){super(...arguments),this.renderOptions={host:this},this._$Do=void 0}createRenderRoot(){let t=super.createRenderRoot();return this.renderOptions.renderBefore??=t.firstChild,t}update(t){let e=this.render();this.hasUpdated||(this.renderOptions.isConnected=this.isConnected),super.update(t),this._$Do=W(e,this.renderRoot,this.renderOptions)}connectedCallback(){super.connectedCallback(),this._$Do?.setConnected(!0)}disconnectedCallback(){super.disconnectedCallback(),this._$Do?.setConnected(!1)}render(){return A}};y._$litElement$=!0,y.finalized=!0,Ti.litElementHydrateSupport?.({LitElement:y});var Fn=Ti.litElementPolyfillSupport;Fn?.({LitElement:y});(Ti.litElementVersions??=[]).push("4.2.2");window.Vaadin||={};window.Vaadin.featureFlags||={};function Nn(r){return r.replace(/-[a-z]/gu,t=>t[1].toUpperCase())}var Q={};function C(r,t="25.4.1"){if(Object.defineProperty(r,"version",{get(){return t}}),r.experimental){let i=typeof r.experimental=="string"?r.experimental:`${Nn(r.is.split("-").slice(1).join("-"))}Component`;if(!window.Vaadin.featureFlags[i]&&!Q[i]){Q[i]=new Set,Q[i].add(r),Object.defineProperty(window.Vaadin.featureFlags,i,{get(){return Q[i].size===0},set(s){s&&Q[i].size>0&&(Q[i].forEach(o=>{customElements.define(o.is,o)}),Q[i].clear())}});return}else if(Q[i]){Q[i].add(r);return}}let e=customElements.get(r.is);if(!e)customElements.define(r.is,r);else{let i=e.version;i&&r.version&&i===r.version?console.warn(`The component ${r.is} has been loaded twice`):console.error(`Tried to define ${r.is} version ${r.version} when version ${e.version} is already in use. Something will probably break.`)}}var ss=function(){};var os=0,ns=0,$e=[],Ai=!1;function Bn(){Ai=!1;let r=$e.length;for(let t=0;t<r;t++){let e=$e[t];if(e)try{e()}catch(i){setTimeout(()=>{throw i})}}$e.splice(0,r),ns+=r}var L={after(r){return{run(t){return window.setTimeout(t,r)},cancel(t){window.clearTimeout(t)}}},run(r,t){return window.setTimeout(r,t)},cancel(r){window.clearTimeout(r)}};var B={run(r){return window.requestAnimationFrame(r)},cancel(r){window.cancelAnimationFrame(r)}};var It={run(r){return window.requestIdleCallback?window.requestIdleCallback(r):window.setTimeout(r,16)},cancel(r){window.cancelIdleCallback?window.cancelIdleCallback(r):window.clearTimeout(r)}};var $={run(r){Ai||(Ai=!0,queueMicrotask(()=>Bn())),$e.push(r);let t=os;return os+=1,t},cancel(r){let t=r-ns;if(t>=0){if(!$e[t])throw new Error(`invalid async handle: ${r}`);$e[t]=null}}};var it=new Set,g=class r{static debounce(t,e,i){return t instanceof r?t._cancelAsync():t=new r,t.setConfig(e,i),t}constructor(){this._asyncModule=null,this._callback=null,this._timer=null}setConfig(t,e){this._asyncModule=t,this._callback=e,this._timer=this._asyncModule.run(()=>{this._timer=null,it.delete(this),this._callback()})}cancel(){this.isActive()&&(this._cancelAsync(),it.delete(this))}_cancelAsync(){this.isActive()&&(this._asyncModule.cancel(this._timer),this._timer=null)}flush(){this.isActive()&&(this.cancel(),this._callback())}isActive(){return this._timer!=null}};function kt(r){it.add(r)}function Hn(){let r=!!it.size;return it.forEach(t=>{try{t.flush()}catch(e){setTimeout(()=>{throw e})}}),r}var be=()=>{let r;do r=Hn();while(r)};var J=[];function Ii(r,t,e=r.getAttribute("dir")){t?r.setAttribute("dir",t):e!=null&&r.removeAttribute("dir")}function ki(){return document.documentElement.getAttribute("dir")}function Vn(){let r=ki();J.forEach(t=>{Ii(t,r)})}var jn=new MutationObserver(Vn);jn.observe(document.documentElement,{attributes:!0,attributeFilter:["dir"]});var G=r=>class extends r{static get properties(){return{dir:{type:String,value:"",reflectToAttribute:!0,converter:{fromAttribute:e=>e||"",toAttribute:e=>e===""?null:e}}}}get __isRTL(){return this.getAttribute("dir")==="rtl"}connectedCallback(){super.connectedCallback(),(!this.hasAttribute("dir")||this.__restoreSubscription)&&(this.__subscribe(),Ii(this,ki(),null))}attributeChangedCallback(e,i,s){if(super.attributeChangedCallback(e,i,s),e!=="dir")return;let o=ki(),n=s===o&&J.indexOf(this)===-1,l=!s&&i&&J.indexOf(this)===-1;n||l?(this.__subscribe(),Ii(this,o,s)):s!==o&&i===o&&this.__unsubscribe()}disconnectedCallback(){super.disconnectedCallback(),this.__restoreSubscription=J.includes(this),this.__unsubscribe()}_valueToNodeAttribute(e,i,s){s==="dir"&&i===""&&!e.hasAttribute("dir")||super._valueToNodeAttribute(e,i,s)}_attributeToProperty(e,i,s){e==="dir"&&!i?this.dir="":super._attributeToProperty(e,i,s)}__subscribe(){J.includes(this)||J.push(this)}__unsubscribe(){J.includes(this)&&J.splice(J.indexOf(this),1)}};window.Vaadin||(window.Vaadin={});window.Vaadin.registrations||(window.Vaadin.registrations=[]);window.Vaadin.developmentModeCallback||(window.Vaadin.developmentModeCallback={});window.Vaadin.developmentModeCallback["vaadin-usage-statistics"]=function(){ss()};var $i,as=new Set,P=r=>class extends G(r){static _ensureRegistrations(){let{is:e}=this;if(e&&!as.has(e)){window.Vaadin.registrations.push(this),as.add(e);let i=window.Vaadin.developmentModeCallback;i&&($i=g.debounce($i,It,()=>{i["vaadin-usage-statistics"]()}),kt($i))}}constructor(){super(),document.doctype===null&&console.warn('Vaadin components require the "standards mode" declaration. Please add <!DOCTYPE html> to the HTML document.'),this.constructor._ensureRegistrations()}};var ls=new WeakMap;function Un(r,t){let e=t;for(;e;){if(ls.get(e)===r)return!0;e=Object.getPrototypeOf(e)}return!1}function I(r){return t=>{if(Un(r,t))return t;let e=r(t);return ls.set(e,r),e}}function ye(r,t){return r.split(".").reduce((e,i)=>e?e[i]:void 0,t)}function ds(r,t,e){let i=r.split("."),s=i.pop(),o=i.reduce((n,l)=>n[l],e);o[s]=t}var Mi={},Wn=/([A-Z])/gu;function hs(r){return Mi[r]||(Mi[r]=r.replace(Wn,"-$1").toLowerCase()),Mi[r]}function cs(r){return r[0].toUpperCase()+r.substring(1)}function zi(r){let[t,e]=r.split("("),i=e.replace(")","").split(",").map(s=>s.trim());return{method:t,observerProps:i}}function Pi(r,t){return Object.prototype.hasOwnProperty.call(r,t)||(r[t]=new Map(r[t])),r[t]}var qn=r=>{class t extends r{static enabledWarnings=[];static createProperty(i,s){[String,Boolean,Number,Array].includes(s)&&(s={type:s}),s?.reflectToAttribute&&(s.reflect=!0),super.createProperty(i,s)}static getOrCreateMap(i){return Pi(this,i)}static finalize(){if(window.litIssuedWarnings&&(window.litIssuedWarnings.add("no-override-create-property"),window.litIssuedWarnings.add("no-override-get-property-descriptor")),super.finalize(),Array.isArray(this.observers)){let i=this.getOrCreateMap("__complexObservers");this.observers.forEach(s=>{let{method:o,observerProps:n}=zi(s);i.set(o,n)})}}static addCheckedInitializer(i){super.addInitializer(s=>{s instanceof this&&i(s)})}static getPropertyDescriptor(i,s,o){let n=super.getPropertyDescriptor(i,s,o),l=n;if(this.getOrCreateMap("__propKeys").set(i,s),o.sync&&(l={get:n.get,set(a){let d=this[i];yt(a,d)&&(this[s]=a,this.requestUpdate(i,d,o),this.hasUpdated&&this.performUpdate())},configurable:!0,enumerable:!0}),o.readOnly){let a=l.set;this.addCheckedInitializer(d=>{d[`_set${cs(i)}`]=function(c){a.call(d,c)}}),l={get:l.get,set(){},configurable:!0,enumerable:!0}}if("value"in o&&this.addCheckedInitializer(a=>{let d=typeof o.value=="function"?o.value.call(a):o.value;o.readOnly?a[`_set${cs(i)}`](d):a[i]=d}),o.observer){let a=o.observer;this.getOrCreateMap("__observers").set(i,a),this.addCheckedInitializer(d=>{d[a]||console.warn(`observer method ${a} not defined`)})}if(o.notify){if(!this.__notifyProps)this.__notifyProps=new Set;else if(!this.hasOwnProperty("__notifyProps")){let a=this.__notifyProps;this.__notifyProps=new Set(a)}this.__notifyProps.add(i)}if(o.computed){let a=`__assignComputed${i}`,d=zi(o.computed);this.prototype[a]=function(...c){this[i]=this[d.method](...c)},this.getOrCreateMap("__computedObservers").set(a,d.observerProps)}return o.attribute||(o.attribute=hs(i)),l}static get polylitConfig(){return{asyncFirstRender:!1}}connectedCallback(){super.connectedCallback();let{polylitConfig:i}=this.constructor;!this.hasUpdated&&!i.asyncFirstRender&&this.performUpdate()}firstUpdated(){super.firstUpdated(),this.$||(this.$={}),this.renderRoot.querySelectorAll("[id]").forEach(i=>{this.$[i.id]=i})}ready(){}willUpdate(i){this.constructor.__computedObservers&&this.__runComplexObservers(i,this.constructor.__computedObservers)}updated(i){let s=this.__isReadyInvoked;this.__isReadyInvoked=!0,this.constructor.__observers&&this.__runObservers(i,this.constructor.__observers),this.constructor.__complexObservers&&this.__runComplexObservers(i,this.constructor.__complexObservers),this.__dynamicPropertyObservers&&this.__runDynamicObservers(i,this.__dynamicPropertyObservers),this.__dynamicMethodObservers&&this.__runComplexObservers(i,this.__dynamicMethodObservers),this.constructor.__notifyProps&&this.__runNotifyProps(i,this.constructor.__notifyProps),s||this.ready()}setProperties(i){Object.entries(i).forEach(([s,o])=>{let n=this.constructor.__propKeys.get(s),l=this[n];this[n]=o,this.requestUpdate(s,l)}),this.hasUpdated&&this.performUpdate()}_createMethodObserver(i){let s=Pi(this,"__dynamicMethodObservers"),{method:o,observerProps:n}=zi(i);s.set(o,n)}_createPropertyObserver(i,s){Pi(this,"__dynamicPropertyObservers").set(s,i)}__runComplexObservers(i,s){s.forEach((o,n)=>{o.some(l=>i.has(l))&&(this[n]?this[n](...o.map(l=>this[l])):console.warn(`observer method ${n} not defined`))})}__runDynamicObservers(i,s){s.forEach((o,n)=>{i.has(o)&&this[n]&&this[n](this[o],i.get(o))})}__runObservers(i,s){i.forEach((o,n)=>{let l=s.get(n);l!==void 0&&this[l]&&this[l](this[n],o)})}__runNotifyProps(i,s){i.forEach((o,n)=>{s.has(n)&&this.dispatchEvent(new CustomEvent(`${hs(n)}-changed`,{detail:{value:this[n]}}))})}_get(i,s){return ye(i,s)}_set(i,s,o){ds(i,s,o)}}return t},S=I(qn);function Me(r){try{CSS.registerProperty(r)}catch(t){if(t instanceof DOMException&&t.name==="InvalidModificationError")console.warn(`The CSS property ${r.name} has already been registered.`);else throw t}}var us=(r,...t)=>{let e=document.createElement("style");e.id=r,e.textContent=t.map(i=>i.toString()).join(`
`),document.head.insertAdjacentElement("afterbegin",e)};var $t=class r extends EventTarget{#e;#t=new Set;#i;#r=!1;constructor(t){super(),this.#e=t,this.#i=new CSSStyleSheet}#o(t){let{propertyName:e}=t;this.#t.has(e)&&this.dispatchEvent(new CustomEvent("property-changed",{detail:{propertyName:e}}))}observe(t){this.connect(),!this.#t.has(t)&&(this.#t.add(t),this.#i.replaceSync(`
      :root::before, :host::before {
        content: '' !important;
        position: absolute !important;
        top: -9999px !important;
        left: -9999px !important;
        visibility: hidden !important;
        transition: 1ms allow-discrete step-end !important;
        transition-property: ${[...this.#t].join(", ")} !important;
      }
    `))}connect(){this.#r||(this.#e.adoptedStyleSheets.unshift(this.#i),this.#s.addEventListener("transitionstart",t=>this.#o(t)),this.#s.addEventListener("transitionend",t=>this.#o(t)),this.#r=!0)}disconnect(){this.#t.clear(),this.#e.adoptedStyleSheets=this.#e.adoptedStyleSheets.filter(t=>t!==this.#i),this.#s.removeEventListener("transitionstart",this.#o),this.#s.removeEventListener("transitionend",this.#o),this.#r=!1}get#s(){return this.#e.documentElement??this.#e.host}static for(t){return t.__cssPropertyObserver||=new r(t),t.__cssPropertyObserver}};function Gn(r){let{baseStyles:t,themeStyles:e,elementStyles:i,lumoInjector:s}=r.constructor,o=r.__lumoStyleSheet;return o?[...s.includeBaseStyles?t??i:[],o,...e??[]]:i}function Ri(r){vt(r.shadowRoot,Gn(r))}function Oi(r,t){r.__lumoStyleSheet=t,Ri(r)}function Mt(r){r.__lumoStyleSheet=void 0,Ri(r)}var ps=new Set;function Di(r){ps.has(r)||(ps.add(r),console.warn(r))}var fs=new WeakMap;function _s(r){try{return r.media.mediaText}catch{return Di('[LumoInjector] Browser denied to access property "mediaText" for some CSS rules, so they were skipped.'),""}}function Kn(r){try{return r.cssRules}catch{return Di('[LumoInjector] Browser denied to access property "cssRules" for some CSS stylesheets, so they were skipped.'),[]}}function ms(r,t={tags:new Map,modules:new Map}){for(let e of Kn(r)){if(e instanceof CSSImportRule){let i=_s(e);i.startsWith("lumo_")?t.modules.set(i,[...e.styleSheet.cssRules]):ms(e.styleSheet,t);continue}if(e instanceof CSSMediaRule){let i=_s(e);i.startsWith("lumo_")&&t.modules.set(i,[...e.cssRules]);continue}if(e instanceof CSSStyleRule&&e.cssText.includes("-inject")){for(let i of e.style){let s=i.match(/^--_lumo-(.*)-inject-modules$/u)?.[1];if(!s)continue;let o=e.style.getPropertyValue(i);t.tags.set(s,o.split(",").map(n=>n.trim().replace(/'|"/gu,"")))}continue}}return t}function gs(r){let t=new Map,e=new Map;for(let i of r){let s=fs.get(i);s||(s=ms(i),fs.set(i,s)),t=new Map([...t,...s.tags]),e=new Map([...e,...s.modules])}return{tags:t,modules:e}}function Li(r){return`--_lumo-${r.is}-inject`}var zt=class{#e;#t;#i=new Map;#r=new Map;constructor(t=document){this.#e=t,this.handlePropertyChange=this.handlePropertyChange.bind(this),this.#t=$t.for(t),this.#t.addEventListener("property-changed",this.handlePropertyChange)}disconnect(){this.#t.removeEventListener("property-changed",this.handlePropertyChange),this.#i.clear(),this.#r.values().forEach(t=>t.forEach(Mt))}forceUpdate(){for(let t of this.#i.keys())this.#s(t)}componentConnected(t){let{lumoInjector:e}=t.constructor,{is:i}=e;this.#r.set(i,this.#r.get(i)??new Set),this.#r.get(i).add(t);let s=this.#i.get(i);if(s){s.cssRules.length>0&&Oi(t,s);return}this.#o(i);let o=Li(e);this.#t.observe(o)}componentDisconnected(t){let{is:e}=t.constructor.lumoInjector;this.#r.get(e)?.delete(t),Mt(t)}handlePropertyChange(t){let{propertyName:e}=t.detail,i=e.match(/^--_lumo-(.*)-inject$/u)?.[1];i&&this.#s(i)}#o(t){this.#i.set(t,new CSSStyleSheet),this.#s(t)}#s(t){let{tags:e,modules:i}=gs(this.#n),s=(e.get(t)??[]).flatMap(n=>i.get(n)??[]).map(n=>n.cssText).join(`
`),o=this.#i.get(t);o.replaceSync(s),this.#r.get(t)?.forEach(n=>{s?Oi(n,o):Mt(n)})}get#n(){let t=new Set;for(let e of[this.#e,document])t=t.union(new Set(e.styleSheets)),t=t.union(new Set(e.adoptedStyleSheets));return[...t]}};var vs=new Set;function bs(r){let t=r.getRootNode();return t.host&&t.host.constructor.version?bs(t.host):t}var E=r=>class extends r{static finalize(){super.finalize();let e=Li(this.lumoInjector);this.is&&!vs.has(e)&&(vs.add(e),Me({name:e,syntax:"<number>",inherits:!0,initialValue:"0"}))}static get lumoInjector(){return{is:this.is,includeBaseStyles:!1}}connectedCallback(){super.connectedCallback();let e=bs(this);e.__lumoInjectorDisabled||this.isConnected&&(e.__lumoInjector||=new zt(e),this.__lumoInjector=e.__lumoInjector,this.__lumoInjector.componentConnected(this))}disconnectedCallback(){super.disconnectedCallback(),this.__lumoInjector&&(this.__lumoInjector.componentDisconnected(this),this.__lumoInjector=void 0)}};var ys=r=>class extends r{static get properties(){return{_theme:{type:String,readOnly:!0}}}static get observedAttributes(){return[...super.observedAttributes,"theme"]}attributeChangedCallback(e,i,s){super.attributeChangedCallback(e,i,s),e==="theme"&&this._set_theme(s)}};var Fi=[],Xn=new Set,Yn=new Set;function Zn(r){return r&&Object.prototype.hasOwnProperty.call(r,"__themes")}function Qn(r,t){return(r||"").split(" ").some(e=>new RegExp(`^${e.split("*").join(".*")}$`,"u").test(t))}function Jn(r){return r.map(t=>t.cssText).join(`
`)}var ea="vaadin-themable-mixin-style";function ta(r,t){let e=document.createElement("style");e.id=ea,e.textContent=Jn(r),t.content.appendChild(e)}function ia(r=""){let t=0;return r.startsWith("lumo-")||r.startsWith("material-")?t=1:r.startsWith("vaadin-")&&(t=2),t}function xs(r){let t=[];return r.include&&[].concat(r.include).forEach(e=>{let i=Fi.find(s=>s.moduleId===e);i?t.push(...xs(i),...i.styles):console.warn(`Included moduleId ${e} not found in style registry`)},r.styles),t}function ra(r){let t=`${r}-default-theme`,e=Fi.filter(i=>i.moduleId!==t&&Qn(i.themeFor,r)).map(i=>({...i,styles:[...xs(i),...i.styles],includePriority:ia(i.moduleId)})).sort((i,s)=>s.includePriority-i.includePriority);return e.length>0?e:Fi.filter(i=>i.moduleId===t)}var T=r=>class extends ys(r){constructor(){super(),Xn.add(new WeakRef(this))}static finalize(){if(super.finalize(),this.is&&Yn.add(this.is),this.elementStyles)return;let e=this.prototype._template;!e||Zn(this)||ta(this.getStylesForThis(),e)}static finalizeStyles(e){return this.baseStyles=e?[e].flat(1/0):[],this.themeStyles=this.getStylesForThis(),[...this.baseStyles,...this.themeStyles]}static getStylesForThis(){let e=r.__themes||[],i=Object.getPrototypeOf(this.prototype),s=(i?i.constructor.__themes:[])||[];this.__themes=[...e,...s,...ra(this.is)];let o=this.__themes.flatMap(n=>n.styles);return o.filter((n,l)=>l===o.lastIndexOf(n))}};["--vaadin-text-color","--vaadin-text-color-disabled","--vaadin-text-color-secondary","--vaadin-border-color","--vaadin-border-color-secondary","--vaadin-background-color"].forEach(r=>{Me({name:r,syntax:"<color>",inherits:!0,initialValue:"transparent"})});us("vaadin-base",v`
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
  `);var ws=v`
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
`;var ze=new WeakMap,Pt=new WeakMap,Rt={},Ni=0,Cs=r=>r?.nodeType===Node.ELEMENT_NODE,Bi=(...r)=>{console.error(`Error: ${r.join(" ")}. Skip setting aria-hidden.`)},sa=(r,t)=>Cs(r)?t.map(e=>{if(!Cs(e))return Bi(e,"is not a valid element"),null;let i=e;for(;i&&i!==r;){if(r.contains(i))return e;i=i.getRootNode().host}return Bi(e,"is not contained inside",r),null}).filter(e=>!!e):(Bi(r,"is not a valid element"),[]),oa=(r,t,e,i)=>{let s=sa(t,Array.isArray(r)?r:[r]);Rt[e]||(Rt[e]=new WeakMap);let o=Rt[e],n=[],l=new Set,a=new Set(s),d=h=>{if(!h||l.has(h))return;l.add(h);let u=h.assignedSlot;u&&d(u),d(h.parentNode||h.host)};s.forEach(d);let c=h=>{if(!h||a.has(h))return;let u=h.shadowRoot;(u?[...h.children,...u.children]:[...h.children]).forEach(_=>{if(!["template","script","style"].includes(_.localName))if(l.has(_))c(_);else{let b=_.getAttribute(i),N=b!==null&&b!=="false",R=(ze.get(_)||0)+1,x=(o.get(_)||0)+1;ze.set(_,R),o.set(_,x),n.push(_),R===1&&N&&Pt.set(_,!0),x===1&&_.setAttribute(e,"true"),N||_.setAttribute(i,"true")}})};return c(t),l.clear(),Ni+=1,()=>{n.forEach(h=>{let u=ze.get(h)-1,f=o.get(h)-1;ze.set(h,u),o.set(h,f),u||(Pt.has(h)?Pt.delete(h):h.removeAttribute(i)),f||h.removeAttribute(e)}),Ni-=1,Ni||(ze=new WeakMap,ze=new WeakMap,Pt=new WeakMap,Rt={})}},Ss=(r,t=document.body,e="data-aria-hidden")=>{let i=Array.from(Array.isArray(r)?r:[r]);return t&&i.push(...Array.from(t.querySelectorAll("[aria-live]"))),oa(i,t,e,"aria-hidden")};var kd="inert"in HTMLElement.prototype;var Ot=class{#e=null;constructor(t,e){this.host=t,this.callback=typeof e=="function"?e:()=>t}showModal(){let t=this.callback();this.#e=Ss(t)}close(){this.#e&&(this.#e(),this.#e=null)}};var Vi=!1;window.addEventListener("keydown",()=>{Vi=!0},{capture:!0});window.addEventListener("mousedown",()=>{Vi=!1},{capture:!0});function ne(){return Vi}function Es(r){let t=r.style;if(t.visibility==="hidden"||t.display==="none")return!0;let e=window.getComputedStyle(r);return e.visibility==="hidden"||e.display==="none"}function na(r,t){let e=Math.max(r.tabIndex,0),i=Math.max(t.tabIndex,0);return e===0||i===0?i>e:e>i}function aa(r,t){let e=[];for(;r.length>0&&t.length>0;)na(r[0],t[0])?e.push(t.shift()):e.push(r.shift());return e.concat(r,t)}function Hi(r){let t=r.length;if(t<2)return r;let e=Math.ceil(t/2),i=Hi(r.slice(0,e)),s=Hi(r.slice(e));return aa(i,s)}function Ts(r){return r.checkVisibility?!r.checkVisibility({visibilityProperty:!0}):r.offsetParent===null&&r.clientWidth===0&&r.clientHeight===0?!0:Es(r)}function ji(r){return r.matches("input, select, textarea, button, object")?r.matches(":not([disabled])"):r.matches("a[href], area[href], iframe, [tabindex], [contentEditable]")}function Pe(r){return r.getRootNode().activeElement===r}function la(r){if(!ji(r))return-1;let t=r.getAttribute("tabindex")||0;return Number(t)}function As(r,t){if(r.nodeType!==Node.ELEMENT_NODE||Es(r))return!1;let e=r,i=la(e),s=i>0;i>=0&&t.push(e);let o;return e.localName==="slot"?o=e.assignedNodes({flatten:!0}):o=(e.shadowRoot||e).children,[...o].forEach(n=>{s=As(n,t)||s}),s}function Is(r){let t=[];return As(r,t)?Hi(t):t}var Ui=[];var Dt=class{trapNode=null;constructor(t){this.host=t}get#e(){return Is(this.trapNode)}get#t(){let t=this.#e;return t.indexOf(t.filter(Pe).pop())}hostConnected(){document.addEventListener("keydown",this.#i)}hostDisconnected(){document.removeEventListener("keydown",this.#i)}trapFocus(t){if(this.trapNode=t,this.#e.length===0)throw this.trapNode=null,new Error("The trap node should have at least one focusable descendant or be focusable itself.");Ui.push(this),this.#t===-1&&this.#e[0].focus({focusVisible:ne()})}releaseFocus(){this.trapNode=null,Ui.pop()}#i=t=>{if(this.trapNode&&this===Array.from(Ui).pop()&&t.key==="Tab"){if(t.defaultPrevented)return;t.preventDefault();let e=t.shiftKey;this.#r(e)}};#r(t=!1){let e=this.#e,i=t?-1:1,s=this.#t,o=(e.length+s+i)%e.length,n=e[o];n.focus({focusVisible:!0}),n.localName==="input"&&n.select()}};var da=["__proto__","constructor","prototype"],Lt=r=>{if(!r||typeof r!="object")return!1;let t=Object.getPrototypeOf(r);return t===Object.prototype||t===null};function ks(r,t,e){return!Lt(r)||!Lt(t)||Object.keys(t).forEach(i=>{if(da.includes(i))return;let s=t[i];if(Lt(s)){if(!Object.hasOwn(r,i)||!Lt(r[i])){if(e&&Object.hasOwn(r,i)&&r[i])return;r[i]={}}ks(r[i],s,e)}else e&&Array.isArray(s)?r[i]=[...s]:(!e||s!=null)&&(r[i]=s)}),r}function $s(r,...t){return t.forEach(e=>ks(r,e,!0)),r}var Re=r=>class extends r{static get properties(){return{i18n:{type:Object},__effectiveI18n:{type:Object,sync:!0}}}static get defaultI18n(){return{}}constructor(){super(),this.__updateEffectiveI18n()}get i18n(){return this.__customI18n}set i18n(e){e!==this.__customI18n&&(this.__customI18n=e,this.__updateEffectiveI18n())}__updateEffectiveI18n(){this.__effectiveI18n=$s({},this.constructor.defaultI18n,this.__customI18n)}};var ha={drawer:"Drawer"},Ms=r=>class extends Re(r){static get properties(){return{primarySection:{type:String,value:"navbar",notify:!0,reflectToAttribute:!0,observer:"__primarySectionChanged",sync:!0},drawerOpened:{type:Boolean,notify:!0,value:!0,reflectToAttribute:!0,observer:"__drawerOpenedChanged",sync:!0},overlay:{type:Boolean,notify:!0,readOnly:!0,value:!1,reflectToAttribute:!0,observer:"__overlayChanged",sync:!0},closeDrawerOn:{type:String,value:"vaadin-router-location-changed",observer:"_closeDrawerOnChanged"}}}static get observers(){return["__i18nChanged(__effectiveI18n)"]}static get defaultI18n(){return ha}static dispatchCloseOverlayDrawerEvent(){window.dispatchEvent(new CustomEvent("close-overlay-drawer"))}get i18n(){return super.i18n}set i18n(e){super.i18n=e}constructor(){super(),this.__drawerToggleClickListener=this._drawerToggleClick.bind(this),this.__onDrawerKeyDown=this.__onDrawerKeyDown.bind(this),this.__closeOverlayDrawerListener=this.__closeOverlayDrawer.bind(this),this.__trapFocusInDrawer=this.__trapFocusInDrawer.bind(this),this.__releaseFocusFromDrawer=this.__releaseFocusFromDrawer.bind(this),this.__ariaModalController=new Ot(this,()=>[...this.querySelectorAll('vaadin-drawer-toggle, [slot="drawer"]')]),this.__focusTrapController=new Dt(this)}connectedCallback(){super.connectedCallback(),this.__resizeObserver=new ResizeObserver(e=>this.__onResize(e)),this.__resizeObserver.observe(this),this.__resizeObserver.observe(this.$.drawer),this.__resizeObserver.observe(this.$.navbarTop),this.__resizeObserver.observe(this.$.navbarBottom),this.addEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.addEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.addEventListener("keydown",this.__onDrawerKeyDown)}ready(){super.ready(),this.addController(this.__focusTrapController),this.__setAriaExpanded(),this.__updateDrawerSize(),this._blockAnimationUntilAfterNextRender();let{overlayMode:e,touchOptimized:i}=this.__readCSSState();this.__setOverlayMode(e),this.__setTouchOptimized(i);let{drawerOffsetSize:s,navbarTopOffsetSize:o,navbarBottomOffsetSize:n}=this.__readCSSState();this.__setDrawerOffsetSize(s),this.__setNavbarTopOffsetSize(o),this.__setNavbarBottomOffsetSize(n),this.$.drawer.addEventListener("transitionstart",()=>{this.__isDrawerAnimating=!0}),this.$.drawer.addEventListener("transitionend",()=>{this.__isDrawerAnimating=!1,this.__scheduleResize(this.$.drawer)})}disconnectedCallback(){super.disconnectedCallback(),this.__resizeObserver.disconnect(),this.removeEventListener("drawer-toggle-click",this.__drawerToggleClickListener),window.removeEventListener("close-overlay-drawer",this.__closeOverlayDrawerListener),window.removeEventListener("keydown",this.__onDrawerKeyDown)}__onNavbarSlotChange(){let{touchOptimized:e}=this.__readCSSState();this.__setTouchOptimized(e),this.toggleAttribute("has-navbar",!!this.querySelector('[slot="navbar"]'));let{navbarTopOffsetSize:i,navbarBottomOffsetSize:s}=this.__readCSSState();this.__setNavbarTopOffsetSize(i),this.__setNavbarBottomOffsetSize(s)}__onDrawerSlotChange(){this.__updateDrawerSize(),this.toggleAttribute("has-drawer",!!this.querySelector('[slot="drawer"]'));let{drawerOffsetSize:e}=this.__readCSSState();this.__setDrawerOffsetSize(e)}__onResize(e){cancelAnimationFrame(this.__resizeRaf);let i=e.some(({target:h})=>h===this),s=e.some(({target:h})=>[this.$.navbarTop,this.$.navbarBottom].includes(h)),{overlayMode:o,touchOptimized:n,drawerOffsetSize:l,navbarTopOffsetSize:a,navbarBottomOffsetSize:d}=this.__readCSSState(),c=this.__isDrawerAnimating;this.__resizeRaf=requestAnimationFrame(()=>{i&&(this._blockAnimationUntilAfterNextRender(),this.__setOverlayMode(o)),(i||s)&&this.__setTouchOptimized(n),c||(this.__setDrawerOffsetSize(l),this.__setNavbarTopOffsetSize(a),this.__setNavbarBottomOffsetSize(d))})}__primarySectionChanged(e){["navbar","drawer"].includes(e)||(this.primarySection="navbar")}__drawerOpenedChanged(e,i){this.overlay&&(e?this.__trapFocusInDrawer():i&&this.__releaseFocusFromDrawer()),this.__setAriaExpanded()}__overlayChanged(e,i){i&&this.__restoreFocus()}__i18nChanged(){this.__updateDrawerAriaAttributes()}_drawerToggleClick(e){e.stopPropagation(),this.drawerOpened=!this.drawerOpened}__closeOverlayDrawer(){this.overlay&&(this.drawerOpened=!1)}__setAriaExpanded(){let e=this.querySelector("vaadin-drawer-toggle");e&&e.setAttribute("aria-expanded",this.drawerOpened)}__updateDrawerSize(){this.querySelectorAll("[slot=drawer]").length===0?(this.$.drawer.setAttribute("hidden",""),this.style.setProperty("--_vaadin-app-layout-drawer-width",0)):(this.$.drawer.removeAttribute("hidden"),this.style.removeProperty("--_vaadin-app-layout-drawer-width"))}__setDrawerOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-drawer-offset-size",`${e}px`)}__setNavbarTopOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size",`${e}px`)}__setNavbarBottomOffsetSize(e){this.style.setProperty("--_vaadin-app-layout-navbar-offset-size-bottom",`${e}px`)}__setOverlayMode(e){!this.overlay&&e&&(this._drawerStateSaved=this.drawerOpened,this.drawerOpened=!1),this._setOverlay(e),!this.overlay&&this._drawerStateSaved&&(this.drawerOpened=this._drawerStateSaved,this._drawerStateSaved=null),this.__updateDrawerAriaAttributes()}__updateDrawerAriaAttributes(){let e=this.$.drawer;this.overlay?(e.setAttribute("role","dialog"),e.setAttribute("aria-modal","true"),e.setAttribute("aria-label",this.__effectiveI18n.drawer)):(e.removeAttribute("role"),e.removeAttribute("aria-modal"),e.removeAttribute("aria-label"))}__drawerTransitionComplete(){return Promise.all(this.$.drawer.getAnimations().map(e=>e.finished))}async __trapFocusInDrawer(){await this.__drawerTransitionComplete(),this.drawerOpened&&(this.$.drawer.setAttribute("tabindex","0"),this.__ariaModalController.showModal(),this.__focusTrapController.trapFocus(this.$.drawer))}async __releaseFocusFromDrawer(){if(await this.__drawerTransitionComplete(),this.drawerOpened)return;this.__restoreFocus();let e=this.querySelector("vaadin-drawer-toggle");e&&e.focus({focusVisible:ne()})}__restoreFocus(){this.__ariaModalController.close(),this.__focusTrapController.releaseFocus(),this.$.drawer.removeAttribute("tabindex")}__onDrawerKeyDown(e){e.key==="Escape"&&this.overlay&&(this.drawerOpened=!1)}_closeDrawerOnChanged(e,i){i&&window.removeEventListener(i,this.__closeOverlayDrawerListener),e&&window.addEventListener(e,this.__closeOverlayDrawerListener)}_onBackdropClick(e){e.currentTarget.style.removeProperty("pointer-events"),this._close()}_onBackdropTouchend(e){if(e.preventDefault(),navigator.standalone){let i=e.currentTarget;i.style.pointerEvents="auto",setTimeout(()=>i.style.removeProperty("pointer-events"),400)}this._close()}_close(){this.drawerOpened=!1}_getCustomPropertyValue(e){return(getComputedStyle(this).getPropertyValue(e)||"").trim().toLowerCase()}__setTouchOptimized(e){let i=this.querySelectorAll('[slot*="navbar"]');i.length>0&&Array.from(i).forEach(n=>{n.getAttribute("slot").indexOf("touch-optimized")>-1&&(n.__touchOptimized=!0),e&&n.__touchOptimized?n.setAttribute("slot","navbar-bottom"):n.setAttribute("slot","navbar")});let s=this.$.navbarTop.querySelector("[name=navbar]").assignedNodes().length>0;this.$.navbarTop.toggleAttribute("hidden",!s);let o=this.$.navbarBottom.querySelector("[name=navbar-bottom]").assignedNodes().length>0;this.$.navbarBottom.toggleAttribute("hidden",!o)}_blockAnimationUntilAfterNextRender(){this.setAttribute("no-anim",""),this.__debounceAnimation=g.debounce(this.__debounceAnimation,B,()=>{setTimeout(()=>{this.removeAttribute("no-anim")})})}__scheduleResize(e){this.__resizeObserver.unobserve(e),this.__resizeObserver.observe(e)}__readCSSState(){return{overlayMode:this._getCustomPropertyValue("--vaadin-app-layout-drawer-overlay")==="true",touchOptimized:this._getCustomPropertyValue("--vaadin-app-layout-touch-optimized")==="true",drawerOffsetSize:this.$.drawer.getBoundingClientRect().width,navbarTopOffsetSize:this.$.navbarTop.getBoundingClientRect().height,navbarBottomOffsetSize:this.$.navbarBottom.getBoundingClientRect().height}}};var Wi=class extends Ms(P(T(S(E(y))))){static get is(){return"vaadin-app-layout"}static get styles(){return ws}render(){return m`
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
    `}};C(Wi);var Ft=v`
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
`;var ca=!1,ua=r=>r,Yi=typeof document.head.style.touchAction=="string",Ki="__polymerGestures",qi="__polymerGesturesHandled",Xi="__polymerGesturesTouchAction",zs=25,Ps=5,pa=2,fa=["mousedown","mousemove","mouseup","click"],_a=[0,1,4,2],ma=(function(){try{return new MouseEvent("test",{buttons:1}).buttons===1}catch{return!1}})();function Zi(r){return fa.indexOf(r)>-1}var Ds=!1;(function(){try{let r=Object.defineProperty({},"passive",{get(){Ds=!0}});window.addEventListener("test",null,r),window.removeEventListener("test",null,r)}catch{}})();function ga(r){if(!(Zi(r)||r==="touchend")&&Yi&&Ds&&ca)return{passive:!0}}var va=navigator.userAgent.match(/iP(?:[oa]d|hone)|Android/u),ba={button:!0,command:!0,fieldset:!0,input:!0,keygen:!0,optgroup:!0,option:!0,select:!0,textarea:!0};function we(r){let t=r.type;if(!Zi(t))return!1;if(t==="mousemove"){let i=r.buttons??1;return r instanceof window.MouseEvent&&!ma&&(i=_a[r.which]||0),!!(i&1)}return(r.button??0)===0}function ya(r){if(r.type==="click"){if(r.detail===0)return!0;let t=ae(r);if(!t.nodeType||t.nodeType!==Node.ELEMENT_NODE)return!0;let e=t.getBoundingClientRect(),i=r.pageX,s=r.pageY;return!(i>=e.left&&i<=e.right&&s>=e.top&&s<=e.bottom)}return!1}var ee={mouse:{target:null,mouseIgnoreJob:null},touch:{x:0,y:0,id:-1,scrollDecided:!1}};function xa(r){let t="auto",e=Fs(r);for(let i=0,s;i<e.length;i++)if(s=e[i],s[Xi]){t=s[Xi];break}return t}function Ls(r,t,e){r.movefn=t,r.upfn=e,document.addEventListener("mousemove",t),document.addEventListener("mouseup",e)}function Oe(r){document.removeEventListener("mousemove",r.movefn),document.removeEventListener("mouseup",r.upfn),r.movefn=null,r.upfn=null}var Fs=window.ShadyDOM&&window.ShadyDOM.noPatch?window.ShadyDOM.composedPath:r=>r.composedPath&&r.composedPath()||[],Qi={},xe=[];function wa(r,t){let e=document.elementFromPoint(r,t),i=e;for(;i?.shadowRoot&&!window.ShadyDOM;){let s=i;if(i=i.shadowRoot.elementFromPoint(r,t),s===i)break;i&&(e=i)}return e}function ae(r){let t=Fs(r);return t.length>0?t[0]:r.target}function Ca(r){let t=r.type,i=r.currentTarget[Ki];if(!i)return;let s=i[t];if(!s)return;if(!r[qi]&&(r[qi]={},t.startsWith("touch"))){let n=r.changedTouches[0];if(t==="touchstart"&&r.touches.length===1&&(ee.touch.id=n.identifier),ee.touch.id!==n.identifier)return;Yi||(t==="touchstart"||t==="touchmove")&&Sa(r)}let o=r[qi];if(!o.skip){for(let n=0,l;n<xe.length;n++)l=xe[n],s[l.name]&&!o[l.name]&&l.flow&&l.flow.start.indexOf(r.type)>-1&&l.reset&&l.reset();for(let n=0,l;n<xe.length;n++)l=xe[n],s[l.name]&&!o[l.name]&&(o[l.name]=!0,l[t](r))}}function Sa(r){let t=r.changedTouches[0],e=r.type;if(e==="touchstart")ee.touch.x=t.clientX,ee.touch.y=t.clientY,ee.touch.scrollDecided=!1;else if(e==="touchmove"){if(ee.touch.scrollDecided)return;ee.touch.scrollDecided=!0;let i=xa(r),s=!1,o=Math.abs(ee.touch.x-t.clientX),n=Math.abs(ee.touch.y-t.clientY);r.cancelable&&(i==="none"?s=!0:i==="pan-x"?s=n>o:i==="pan-y"&&(s=o>n)),s?r.preventDefault():Nt("track")}}function Ce(r,t,e){return Qi[t]?(Ea(r,t,e),!0):!1}function Ea(r,t,e){let i=Qi[t],s=i.deps,o=i.name,n=r[Ki];n||(r[Ki]=n={});for(let l=0,a,d;l<s.length;l++)a=s[l],!(va&&Zi(a)&&a!=="click")&&(d=n[a],d||(n[a]=d={_count:0}),d._count===0&&r.addEventListener(a,Ca,ga(a)),d[o]=(d[o]||0)+1,d._count=(d._count||0)+1);r.addEventListener(t,e),i.touchAction&&Bt(r,i.touchAction)}function Ji(r){xe.push(r),r.emits.forEach(t=>{Qi[t]=r})}function Ta(r){for(let t=0,e;t<xe.length;t++){e=xe[t];for(let i=0,s;i<e.emits.length;i++)if(s=e.emits[i],s===r)return e}return null}function Bt(r,t){Yi&&r instanceof HTMLElement&&$.run(()=>{r.style.touchAction=t}),r[Xi]=t}function er(r,t,e){let i=new Event(t,{bubbles:!0,cancelable:!0,composed:!0});if(i.detail=e,ua(r).dispatchEvent(i),i.defaultPrevented){let s=e.preventer||e.sourceEvent;s?.preventDefault&&s.preventDefault()}}function Nt(r){let t=Ta(r);t.info&&(t.info.prevent=!0)}Ji({name:"downup",deps:["mousedown","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["down","up"],info:{movefn:null,upfn:null},reset(){Oe(this.info)},mousedown(r){if(!we(r))return;let t=ae(r),e=this,i=o=>{we(o)||(rt("up",t,o),Oe(e.info))},s=o=>{we(o)&&rt("up",t,o),Oe(e.info)};Ls(this.info,i,s),rt("down",t,r)},touchstart(r){rt("down",ae(r),r.changedTouches[0],r)},touchend(r){rt("up",ae(r),r.changedTouches[0],r)}});function rt(r,t,e,i){t&&er(t,r,{x:e.clientX,y:e.clientY,sourceEvent:e,preventer:i,prevent(s){return Nt(s)}})}Ji({name:"track",touchAction:"none",deps:["mousedown","touchstart","touchmove","touchend"],flow:{start:["mousedown","touchstart"],end:["mouseup","touchend"]},emits:["track"],info:{x:0,y:0,state:"start",started:!1,moves:[],addMove(r){this.moves.length>pa&&this.moves.shift(),this.moves.push(r)},movefn:null,upfn:null,prevent:!1},reset(){this.info.state="start",this.info.started=!1,this.info.moves=[],this.info.x=0,this.info.y=0,this.info.prevent=!1,Oe(this.info)},mousedown(r){if(!we(r))return;let t=ae(r),e=this,i=o=>{let n=o.clientX,l=o.clientY;Rs(e.info,n,l)&&(e.info.state=e.info.started?o.type==="mouseup"?"end":"track":"start",e.info.state==="start"&&Nt("tap"),e.info.addMove({x:n,y:l}),we(o)||(e.info.state="end",Oe(e.info)),t&&Gi(e.info,t,o),e.info.started=!0)},s=o=>{e.info.started&&i(o),Oe(e.info)};Ls(this.info,i,s),this.info.x=r.clientX,this.info.y=r.clientY},touchstart(r){let t=r.changedTouches[0];this.info.x=t.clientX,this.info.y=t.clientY},touchmove(r){let t=ae(r),e=r.changedTouches[0],i=e.clientX,s=e.clientY;Rs(this.info,i,s)&&(this.info.state==="start"&&Nt("tap"),this.info.addMove({x:i,y:s}),Gi(this.info,t,e),this.info.state="track",this.info.started=!0)},touchend(r){let t=ae(r),e=r.changedTouches[0];this.info.started&&(this.info.state="end",this.info.addMove({x:e.clientX,y:e.clientY}),Gi(this.info,t,e))}});function Rs(r,t,e){if(r.prevent)return!1;if(r.started)return!0;let i=Math.abs(r.x-t),s=Math.abs(r.y-e);return i>=Ps||s>=Ps}function Gi(r,t,e){if(!t)return;let i=r.moves.at(-2),s=r.moves.at(-1),o=s.x-r.x,n=s.y-r.y,l,a=0;i&&(l=s.x-i.x,a=s.y-i.y),er(t,"track",{state:r.state,x:e.clientX,y:e.clientY,dx:o,dy:n,ddx:l,ddy:a,sourceEvent:e,hover(){return wa(e.clientX,e.clientY)}})}Ji({name:"tap",deps:["mousedown","click","touchstart","touchend"],flow:{start:["mousedown","touchstart"],end:["click","touchend"]},emits:["tap"],info:{x:NaN,y:NaN,prevent:!1},reset(){this.info.x=NaN,this.info.y=NaN,this.info.prevent=!1},mousedown(r){we(r)&&(this.info.x=r.clientX,this.info.y=r.clientY)},click(r){we(r)&&Os(this.info,r)},touchstart(r){let t=r.changedTouches[0];this.info.x=t.clientX,this.info.y=t.clientY},touchend(r){Os(this.info,r.changedTouches[0],r)}});function Os(r,t,e){let i=Math.abs(t.clientX-r.x),s=Math.abs(t.clientY-r.y),o=ae(e||t);!o||ba[o.localName]&&o.hasAttribute("disabled")||(isNaN(i)||isNaN(s)||i<=zs&&s<=zs||ya(t))&&(r.prevent||er(o,"tap",{x:t.clientX,y:t.clientY,sourceEvent:t,preventer:e}))}function tr(r,t){return t?t.closest?.(r)||tr(r,t.getRootNode().host):null}function ir(r){return new Set(r?r.split(" ").filter(Boolean):[])}function Ns(r){return r?[...r].join(" "):""}function z(r,t,e){e?r.setAttribute(t,e):r.removeAttribute(t)}function Bs(r){return ir(Array.isArray(r)?r.join(" "):r)}function rr(r,t,e){e=Bs(e);let i=ir(r.getAttribute(t));e.forEach(s=>i.add(s)),z(r,t,Ns(i))}function sr(r,t,e){e=Bs(e);let i=ir(r.getAttribute(t));e.forEach(s=>i.delete(s)),z(r,t,Ns(i))}function De(r){return r.nodeType===Node.TEXT_NODE&&r.textContent.trim()===""}function Hs(r){return r?!!(r.nodeType===Node.ELEMENT_NODE&&(customElements.get(r.localName)||r.children.length>0)||r.textContent?.trim()):!1}var Aa=r=>class extends r{static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}_disabledChanged(e){this._setAriaDisabled(e)}_setAriaDisabled(e){z(this,"aria-disabled",e)}click(){this.disabled||super.click()}},Le=I(Aa);var Ia=r=>class extends r{ready(){super.ready(),this.addEventListener("keydown",e=>{this._onKeyDown(e)}),this.addEventListener("keyup",e=>{this._onKeyUp(e)})}_onKeyDown(e){switch(e.key){case"Enter":this._onEnter(e);break;case"Escape":this._onEscape(e);break;default:break}}_onKeyUp(e){}_onEnter(e){}_onEscape(e){}},Fe=I(Ia);var Vs=r=>class extends Le(Fe(r)){get _activeKeys(){return[" "]}ready(){super.ready(),Ce(this,"down",e=>{this._shouldSetActive(e)&&this._setActive(!0)}),Ce(this,"up",()=>{this._setActive(!1)})}disconnectedCallback(){super.disconnectedCallback(),this._setActive(!1)}_shouldSetActive(e){return!this.disabled}_onKeyDown(e){super._onKeyDown(e),this._shouldSetActive(e)&&this._activeKeys.includes(e.key)&&(this._setActive(!0),document.addEventListener("keyup",i=>{this._activeKeys.includes(i.key)&&this._setActive(!1)},{once:!0}))}_setActive(e){this.toggleAttribute("active",e)}};var ka=r=>class extends r{get _keyboardActive(){return ne()}ready(){this.addEventListener("focusin",e=>{this._shouldSetFocus(e)&&this._setFocused(!0)}),this.addEventListener("focusout",e=>{this._shouldRemoveFocus(e)&&this._setFocused(!1)}),super.ready()}disconnectedCallback(){super.disconnectedCallback(),this.hasAttribute("focused")&&this._setFocused(!1)}focus(e){super.focus(e),e?.focusVisible!==!1&&this.setAttribute("focus-ring","")}_setFocused(e){this.toggleAttribute("focused",e),this.toggleAttribute("focus-ring",e&&this._keyboardActive)}_shouldSetFocus(e){return!0}_shouldRemoveFocus(e){return!0}},Ne=I(ka);var Be=r=>class extends Le(r){static get properties(){return{tabindex:{type:Number,reflectToAttribute:!0,observer:"_tabindexChanged",sync:!0},_lastTabIndex:{type:Number}}}_disabledChanged(e,i){super._disabledChanged(e,i),!this.__shouldAllowFocusWhenDisabled()&&(e?(this.tabindex!==void 0&&(this._lastTabIndex=this.tabindex),this.setAttribute("tabindex","-1")):i&&(this._lastTabIndex!==void 0?this.setAttribute("tabindex",this._lastTabIndex):this.tabindex=void 0))}_tabindexChanged(e){this.__shouldAllowFocusWhenDisabled()||this.disabled&&e!==-1&&(this._lastTabIndex=e,this.setAttribute("tabindex","-1"))}focus(e){(!this.disabled||this.__shouldAllowFocusWhenDisabled())&&super.focus(e)}__shouldAllowFocusWhenDisabled(){return!1}};var $a=["mousedown","mouseup","click","dblclick","keypress","keydown","keyup"],He=r=>class extends Vs(Be(Ne(r))){constructor(){super(),this.__onInteractionEvent=this.__onInteractionEvent.bind(this),$a.forEach(e=>{this.addEventListener(e,this.__onInteractionEvent,!0)}),this.tabindex=0}get _activeKeys(){return["Enter"," "]}ready(){super.ready(),this.hasAttribute("role")||this.setAttribute("role","button"),this.__shouldAllowFocusWhenDisabled()&&this.style.setProperty("--_vaadin-button-disabled-pointer-events","auto")}_onKeyDown(e){super._onKeyDown(e),!(e.altKey||e.shiftKey||e.ctrlKey||e.metaKey)&&this._activeKeys.includes(e.key)&&(e.preventDefault(),this.click())}__onInteractionEvent(e){this.__shouldSuppressInteractionEvent(e)&&e.stopImmediatePropagation()}__shouldSuppressInteractionEvent(e){return this.disabled}};var te=class{constructor(t,e,i={}){this.target=t,this.callback=e,this.forceInitial=i.forceInitial,this._storedNodes=[],this._isSlot=t instanceof HTMLSlotElement,this._connected=!1,this._scheduled=!1,this._boundSchedule=()=>{this._schedule()},this.connect(),i.syncInitial?this.flush():this._schedule()}connect(){this.target.addEventListener("slotchange",this._boundSchedule),this._connected=!0}disconnect(){this.target.removeEventListener("slotchange",this._boundSchedule),this._connected=!1}_schedule(){this._scheduled||(this._scheduled=!0,queueMicrotask(()=>{this._scheduled&&this.flush()}))}flush(){this._connected&&(this._scheduled=!1,this._processNodes())}_collectNodes(){let t=this._isSlot?[this.target]:[...this.target.querySelectorAll("slot")];return[...new Set(t.flatMap(e=>e.assignedNodes({flatten:!0})))]}_groupNodesBySlot(t){let e=new Map;return t.forEach(i=>{let s=i.assignedSlot;e.set(s,e.get(s)??[]),e.get(s).push(i)}),e}_collectMovedNodes(t){let e=this._groupNodesBySlot(t),i=this._groupNodesBySlot(this._storedNodes),s=[];return e.forEach((o,n)=>{let l=i.get(n)||[];new Set(l).difference(new Set(o)).size>0||l.forEach((a,d)=>{o.indexOf(a)!==d&&s.push(a)})}),s}_processNodes(){let t=this._collectNodes(),e=t.filter(o=>!this._storedNodes.includes(o)),i=this._storedNodes.filter(o=>!t.includes(o)),s=this._collectMovedNodes(t);(e.length||i.length||s.length||this.forceInitial)&&this.callback({addedNodes:e,currentNodes:t,movedNodes:s,removedNodes:i}),this.forceInitial&&(this.forceInitial=!1),this._storedNodes=t}};var Ma=0;function le(){return Ma++}var K=class extends EventTarget{static generateId(t,e="default"){return`${e}-${t.localName}-${le()}`}constructor(t,e,i,s={}){super();let{initializer:o,multiple:n,observe:l,useUniqueId:a,uniqueIdPrefix:d}=s;this.host=t,this.slotName=e,this.tagName=i,this.observe=typeof l=="boolean"?l:!0,this.multiple=typeof n=="boolean"?n:!1,this.slotInitializer=o,n&&(this.nodes=[]),a&&(this.defaultId=this.constructor.generateId(t,d||e))}hostConnected(){this.initialized||(this.multiple?this.initMultiple():this.initSingle(),this.observe&&this.observeSlot(),this.initialized=!0)}initSingle(){let t=this.getSlotChild();t?(this.node=t,this.initAddedNode(t)):(t=this.attachDefaultNode(),this.initNode(t))}initMultiple(){let t=this.getSlotChildren();if(t.length===0){let e=this.attachDefaultNode();e&&(this.nodes=[e],this.initNode(e))}else this.nodes=t,t.forEach(e=>{this.initAddedNode(e)})}attachDefaultNode(){let{host:t,slotName:e,tagName:i}=this,s=this.defaultNode;return!s&&i&&(s=document.createElement(i),s instanceof Element&&(e!==""&&s.setAttribute("slot",e),this.defaultNode=s)),s&&(this.node=s,t.appendChild(s)),s}getSlotChildren(){let{slotName:t}=this;return Array.from(this.host.childNodes).filter(e=>e.nodeType===Node.ELEMENT_NODE&&e.hasAttribute("data-slot-ignore")?!1:e.nodeType===Node.ELEMENT_NODE&&e.slot===t||e.nodeType===Node.TEXT_NODE&&e.textContent.trim()&&t==="")}getSlotChild(){return this.getSlotChildren()[0]}initNode(t){let{slotInitializer:e}=this;e&&e(t,this.host)}initCustomNode(t){}teardownNode(t){}initAddedNode(t){t!==this.defaultNode&&(this.initCustomNode(t),this.initNode(t))}observeSlot(){let{slotName:t}=this,e=t===""?"slot:not([name])":`slot[name=${t}]`,i=this.host.shadowRoot.querySelector(e);new te(i,({addedNodes:s,removedNodes:o})=>{let n=this.multiple?this.nodes:[this.node],l=s.filter(a=>!De(a)&&!n.includes(a)&&!(a.nodeType===Node.ELEMENT_NODE&&a.hasAttribute("data-slot-ignore")));o.length&&(this.multiple?this.nodes=n.filter(a=>!o.includes(a)):o.includes(this.node)&&(this.node=null),o.forEach(a=>{this.teardownNode(a)})),l?.length>0&&(this.multiple?(this.defaultNode&&this.defaultNode.remove(),this.nodes=[...n,...l].filter(a=>a!==this.defaultNode),l.forEach(a=>{this.initAddedNode(a)})):(this.node&&this.node.remove(),this.node=l[0],this.initAddedNode(this.node)))})}};var O=class extends K{constructor(t){super(t,"tooltip"),this.setTarget(t)}initCustomNode(t){t.target=this.target,this.ariaTarget!==void 0&&(t.ariaTarget=this.ariaTarget),this.context!==void 0&&(t.context=this.context),this.manual!==void 0&&(t.manual=this.manual),this.position!==void 0&&(t._position=this.position),this.shouldShow!==void 0&&(t.shouldShow=this.shouldShow),this.manual||this.host.setAttribute("has-tooltip",""),this.#t(t),t.addEventListener("content-changed",this.#e)}teardownNode(t){this.manual||this.host.removeAttribute("has-tooltip"),t.removeEventListener("content-changed",this.#e),this.#t(null)}setAriaTarget(t){this.ariaTarget=t;let e=this.node;e&&(e.ariaTarget=t)}setContext(t){this.context=t;let e=this.node;e&&(e.context=t)}setManual(t){this.manual=t;let e=this.node;e&&(e.manual=t)}setPosition(t){this.position=t;let e=this.node;e&&(e._position=t)}setShouldShow(t){this.shouldShow=t;let e=this.node;e&&(e.shouldShow=t)}setTarget(t){this.target=t;let e=this.node;e&&(e.target=t)}open(t){let e=this.node;e?.isConnected&&e._stateController.open(t)}close(t){let e=this.node;e&&e._stateController.close(t)}#e=t=>{this.#t(t.target)};#t(t){this.dispatchEvent(new CustomEvent("tooltip-changed",{detail:{node:t}}))}};var js=v`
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
`;var or=class extends He(G(T(S(E(y))))){static get is(){return"vaadin-drawer-toggle"}static get styles(){return[Ft,js]}static get properties(){return{ariaLabel:{type:String,value:"Toggle navigation panel",reflectToAttribute:!0,sync:!0},_showFallbackIcon:{type:Boolean,value:!1}}}constructor(){super(),this.addEventListener("click",()=>{this.dispatchEvent(new CustomEvent("drawer-toggle-click",{bubbles:!0,composed:!0}))})}render(){return m`
      <slot id="slot" @slotchange="${this._toggleFallbackIcon}">
        <div part="icon"></div>
      </slot>
      <div part="icon" ?hidden="${!this._showFallbackIcon}"></div>
      <slot name="tooltip"></slot>
    `}ready(){super.ready(),this._toggleFallbackIcon(),this._tooltipController=new O(this),this.addController(this._tooltipController)}_toggleFallbackIcon(){let t=this.$.slot.assignedNodes();this._showFallbackIcon=t.length>0&&t.every(e=>De(e))}};C(or);var F={ATTRIBUTE:1,CHILD:2,PROPERTY:3,BOOLEAN_ATTRIBUTE:4,EVENT:5,ELEMENT:6},w=r=>(...t)=>({_$litDirective$:r,values:t}),M=class{constructor(t){}get _$AU(){return this._$AM._$AU}_$AT(t,e,i){this._$Ct=t,this._$AM=e,this._$Ci=i}_$AS(t,e){return this.update(t,e)}update(t,e){return this.render(...e)}};var V=w(class extends M{constructor(r){if(super(r),r.type!==F.ATTRIBUTE||r.name!=="class"||r.strings?.length>2)throw Error("`classMap()` can only be used in the `class` attribute and must be the only part in the attribute.")}render(r){return" "+Object.keys(r).filter(t=>r[t]).join(" ")+" "}update(r,[t]){if(this.st===void 0){this.st=new Set,r.strings!==void 0&&(this.nt=new Set(r.strings.join(" ").split(/\s/).filter(i=>i!=="")));for(let i in t)t[i]&&!this.nt?.has(i)&&this.st.add(i);return this.render(t)}let e=r.element.classList;for(let i of this.st)i in t||(e.remove(i),this.st.delete(i));for(let i in t){let s=!!t[i];s===this.st.has(i)||this.nt?.has(i)||(s?(e.add(i),this.st.add(i)):(e.remove(i),this.st.delete(i)))}return A}});var Ve=v`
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
`;var Us=v`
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
`;var nr=class extends P(T(S(E(y)))){static get is(){return"vaadin-badge"}static get styles(){return[Us,Ve]}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{number:{type:Number}}}render(){let t=(this._theme||"").split(" "),e=t.includes("icon-only"),i=t.includes("number-only"),s=t.includes("dot");return m`
      <div part="icon" class="${V({"sr-only":i||s})}">
        <slot name="icon"></slot>
      </div>
      <div part="number" class="${V({"sr-only":e||s})}">${this.number}</div>
      <div part="content" class="${V({"sr-only":i||e||s})}">
        <slot></slot>
      </div>
    `}willUpdate(t){super.willUpdate(t),t.has("number")&&this.toggleAttribute("has-number",this.number!=null)}firstUpdated(){super.firstUpdated(),this.__contentSlot=this.shadowRoot.querySelector("slot:not([name])"),this.__slotObserver=new te(this.__contentSlot,()=>{this.__updateHasContent()},{syncInitial:!0});let t=this.shadowRoot.querySelector('slot[name="icon"]');this.__iconSlotObserver=new te(t,({currentNodes:e})=>{this.toggleAttribute("has-icon",e.length>0)},{syncInitial:!0}),this.__textObserver=new MutationObserver(()=>{this.__updateHasContent()}),this.__textObserver.observe(this,{characterData:!0,subtree:!0})}__updateHasContent(){let t=this.__contentSlot.assignedNodes({flatten:!0});this.toggleAttribute("has-content",t.some(e=>!De(e)))}};C(nr);var ar=class extends He(P(T(S(E(y))))){static get is(){return"vaadin-button"}static get styles(){return Ft}static get properties(){return{disabled:{type:Boolean,value:!1,observer:"_disabledChanged",reflectToAttribute:!0,sync:!0}}}render(){return m`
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
    `}ready(){super.ready(),this._tooltipController=new O(this),this.addController(this._tooltipController)}__shouldAllowFocusWhenDisabled(){return window.Vaadin.featureFlags.accessibleDisabledButtons}};C(ar);var Ws=(r="vaadin-details-summary")=>v`
  :host {
    align-items: center;
    background: var(--${D(r)}-background, transparent);
    background-origin: border-box;
    border: var(--${D(r)}-border-width, 0) solid
      var(--${D(r)}-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--${D(r)}-border-radius, var(--vaadin-radius-m));
    box-sizing: border-box;
    color: var(--${D(r)}-text-color, var(--vaadin-text-color));
    cursor: var(--vaadin-clickable-cursor);
    display: flex;
    font-size: var(--${D(r)}-font-size, inherit);
    font-weight: var(--${D(r)}-font-weight, 500);
    gap: var(--${D(r)}-gap, 0 var(--vaadin-gap-s));
    height: var(--${D(r)}-height, auto);
    outline: calc(var(--vaadin-focus-ring-width) * var(--_focus-ring, 0)) solid var(--vaadin-focus-ring-color);
    outline-offset: 1px;
    padding: var(
      --${D(r)}-padding,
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
`;var lr=class extends He(G(T(S(E(y))))){static get is(){return"vaadin-details-summary"}static get styles(){return Ws()}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get properties(){return{opened:{type:Boolean,reflectToAttribute:!0}}}render(){return m`
      <span part="toggle" aria-hidden="true"></span>
      <div part="content" role="presentation"><slot></slot></div>
    `}};C(lr);var za=r=>class extends Ne(Be(r)){static get properties(){return{autofocus:{type:Boolean},focusElement:{type:Object,readOnly:!0,observer:"_focusElementChanged",sync:!0},_lastTabIndex:{value:0}}}constructor(){super(),this._boundOnBlur=this._onBlur.bind(this),this._boundOnFocus=this._onFocus.bind(this)}ready(){super.ready(),this.autofocus&&!this.disabled&&requestAnimationFrame(()=>{this.focus()})}focus(e){if(this.focusElement&&!this.disabled){if(this.focusElement.focus({preventScroll:!!e?.preventScroll}),!Pe(this.focusElement))return;e?.focusVisible!==!1&&this.setAttribute("focus-ring","")}}blur(){this.focusElement&&this.focusElement.blur()}click(){this.focusElement&&!this.disabled&&this.focusElement.click()}_focusElementChanged(e,i){e?(e.disabled=this.disabled,this._addFocusListeners(e),this.__forwardTabIndex(this.tabindex)):i&&this._removeFocusListeners(i)}_addFocusListeners(e){e.addEventListener("blur",this._boundOnBlur),e.addEventListener("focus",this._boundOnFocus)}_removeFocusListeners(e){e.removeEventListener("blur",this._boundOnBlur),e.removeEventListener("focus",this._boundOnFocus)}_onFocus(e){e.stopPropagation(),this.dispatchEvent(new Event("focus"))}_onBlur(e){e.stopPropagation(),this.dispatchEvent(new Event("blur"))}_shouldSetFocus(e){return e.target===this.focusElement}_shouldRemoveFocus(e){return e.target===this.focusElement}_disabledChanged(e,i){super._disabledChanged(e,i),this.focusElement&&(this.focusElement.disabled=e),e&&this.blur()}_tabindexChanged(e){this.__forwardTabIndex(e)}__forwardTabIndex(e){e!==void 0&&this.focusElement&&(this.focusElement.tabIndex=e,e!==-1&&(this.tabindex=void 0)),this.disabled&&e&&(e!==-1&&(this._lastTabIndex=e),this.tabindex=void 0),e===void 0&&this.hasAttribute("tabindex")&&this.removeAttribute("tabindex")}},Ht=I(za);var Pa=r=>class extends r{static get properties(){return{stateTarget:{type:Object,observer:"_stateTargetChanged"}}}static get delegateAttrs(){return[]}static get delegateProps(){return[]}ready(){super.ready(),this._createDelegateAttrsObserver(),this._createDelegatePropsObserver()}_stateTargetChanged(e){e&&(this._ensureAttrsDelegated(),this._ensurePropsDelegated())}_createDelegateAttrsObserver(){this._createMethodObserver(`_delegateAttrsChanged(${this.constructor.delegateAttrs.join(", ")})`)}_createDelegatePropsObserver(){this._createMethodObserver(`_delegatePropsChanged(${this.constructor.delegateProps.join(", ")})`)}_ensureAttrsDelegated(){this.constructor.delegateAttrs.forEach(e=>{this._delegateAttribute(e,this[e])})}_ensurePropsDelegated(){this.constructor.delegateProps.forEach(e=>{this._delegateProperty(e,this[e])})}_delegateAttrsChanged(...e){this.constructor.delegateAttrs.forEach((i,s)=>{this._delegateAttribute(i,e[s])})}_delegatePropsChanged(...e){this.constructor.delegateProps.forEach((i,s)=>{this._delegateProperty(i,e[s])})}_delegateAttribute(e,i){this.stateTarget&&(e==="invalid"&&this._delegateAttribute("aria-invalid",i?"true":!1),typeof i=="boolean"?this.stateTarget.toggleAttribute(e,i):z(this.stateTarget,e,i))}_delegateProperty(e,i){this.stateTarget&&(this.stateTarget[e]=i)}},Vt=I(Pa);var j=class extends K{#e;constructor(t,e,i,s={}){super(t,e,i,{...s,useUniqueId:!0})}initCustomNode(t){this.#t(t),this._notifyChange(t)}teardownNode(t){let e=this.getSlotChild();e&&e!==this.defaultNode?this._notifyChange(e):(this.restoreDefaultNode(),this.updateDefaultNode(this.node))}attachDefaultNode(){let t=super.attachDefaultNode();return t&&this.#t(t),t}restoreDefaultNode(){}updateDefaultNode(t){this._notifyChange(t)}observeNode(t){this.#e&&this.#e.disconnect(),this.#e=new MutationObserver(e=>{e.forEach(i=>{let s=i.target,o=s===this.node;i.type==="attributes"?o&&this.#t(s):(o||s.parentElement===this.node)&&this._notifyChange(this.node)})}),this.#e.observe(t,{attributes:!0,attributeFilter:["id"],childList:!0,subtree:!0,characterData:!0})}_notifyChange(t){this.dispatchEvent(new CustomEvent("slot-content-changed",{detail:{hasContent:Hs(t),node:t}}))}#t(t){let e=!this.nodes||t===this.nodes[0];t.nodeType===Node.ELEMENT_NODE&&(!this.multiple||e)&&!t.id&&(t.id=this.defaultId)}};var jt=class extends j{static generateId(t){return super.generateId(t,"content")}constructor(t){super(t,"",null,{multiple:!0})}};var qs=r=>class extends r{static get properties(){return{opened:{type:Boolean,value:!1,reflectToAttribute:!0,notify:!0},_contentElements:{type:Array}}}static get observers(){return["_openedOrContentChanged(opened, _contentElements)"]}constructor(){super(),this._contentController=new jt(this),this._contentController.addEventListener("slot-content-changed",e=>{let i=e.target.nodes||[];this._contentElements=i.filter(s=>s.parentNode===this)})}ready(){super.ready(),this.addController(this._contentController),this.addEventListener("click",({target:e})=>{if(this.disabled||e.localName==="a")return;let i=this.focusElement;i&&(e===i||i.contains(e))&&(this.opened=!this.opened)})}_openedOrContentChanged(e,i){i&&i.forEach(s=>{s.setAttribute("aria-hidden",e?"false":"true")})}};var Ut=class extends j{constructor(t,e){super(t,"summary",e)}initSingle(){super.initSingle(),this.node&&this.node===this.defaultNode&&this._notifyChange(this.node)}setSummary(t){this.summary=t,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{summary:t}=this;t&&t.trim()!==""&&this.attachDefaultNode()}updateDefaultNode(t){t&&(t.textContent=this.summary),super.updateDefaultNode(t)}};var Gs=r=>class extends qs(Ht(Vt(r))){static get properties(){return{summary:{type:String,observer:"_summaryChanged"}}}static get observers(){return["__updateAriaControls(focusElement, _contentElements)","__updateAriaExpanded(focusElement, opened)"]}static get delegateProps(){return["disabled","opened","_theme"]}constructor(){super(),this._summaryController=new Ut(this,"vaadin-details-summary"),this._summaryController.addEventListener("slot-content-changed",e=>{let{node:i}=e.target;this._setFocusElement(i),this.stateTarget=i,this._tooltipController.setTarget(i)}),this._tooltipController=new O(this),this._tooltipController.setPosition("bottom-start")}ready(){super.ready(),this.addController(this._summaryController),this.addController(this._tooltipController)}_delegateProperty(e,i){if(this.stateTarget){if(e==="_theme"){this._delegateAttribute("theme",i);return}super._delegateProperty(e,i)}}_setAriaDisabled(){}_summaryChanged(e){this._summaryController.setSummary(e)}__updateAriaControls(e,i){if(e&&i){let s=i[0];z(e,"aria-controls",s?.id)}}__updateAriaExpanded(e,i){e&&e.setAttribute("aria-expanded",i?"true":"false")}};var dr=class extends Gs(P(T(S(E(y))))){static get is(){return"vaadin-details"}static get styles(){return v`
      :host {
        display: block;
      }

      :host([hidden]),
      :host(:not([opened])) [part='content'] {
        display: none !important;
      }
    `}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return m`
      <slot name="summary"></slot>

      <div part="content">
        <slot></slot>
      </div>

      <slot name="tooltip"></slot>
    `}};C(dr);function Ue(r){return tr("vaadin-grid-cell-content",r)?.assignedSlot?.closest(".cell")}function We(r){return r.__cells||Array.from(r.querySelectorAll(".body-cell"))}function X(r,t){[...r.children].forEach(t)}function Wt(r,t){We(r).forEach(t);let e=r.querySelector(".details-cell");e&&t(e)}function Ks(r,t,e){let i=1;r.forEach(s=>{i%10===0&&(i+=1),s._order=e+i*t,i+=1})}function cr(r,t,e){switch(typeof e){case"boolean":r.toggleAttribute(t,e);break;case"string":r.setAttribute(t,e);break;default:r.removeAttribute(t);break}}function ie(r,t,e){r.classList.toggle(t,e||e===""),r.part.toggle(t,e||e===""),r.part.length===0&&r.removeAttribute("part")}function hr(r,t,e){r.forEach(i=>{ie(i,t,e)})}function st(r,t){let e=We(r);Object.entries(t).forEach(([i,s])=>{cr(r,i,s);let o=`${i}-row`;ie(r,o,s),hr(e,`${o}-cell`,s)})}function ur(r,t){let e=We(r);Object.entries(t).forEach(([i,s])=>{let o=r.getAttribute(i);if(cr(r,i,s),o){let n=`${i}-${o}-row`;ie(r,n,!1),hr(e,`${n}-cell`,!1)}if(s){let n=`${i}-${s}-row`;ie(r,n,s),hr(e,`${n}-cell`,s)}})}function qe(r,t,e,i,s){cr(r,t,e),s&&ie(r,s,!1),ie(r,i||`${t}-cell`,e)}function Xs(r){return We(r).find(t=>t._content.querySelector("vaadin-grid-tree-toggle"))}var je=class r{constructor(t,e){this.__host=t,this.__callback=e,this.__currentSlots=[],this.__onMutation=this.__onMutation.bind(this),this.__observer=new MutationObserver(this.__onMutation),this.__observer.observe(t,{childList:!0}),this.__initialCallDebouncer=g.debounce(this.__initialCallDebouncer,$,()=>this.__onMutation())}disconnect(){this.__observer.disconnect(),this.__initialCallDebouncer.cancel(),this.__toggleSlotChangeListeners(!1)}flush(){this.__onMutation()}__toggleSlotChangeListeners(t){this.__currentSlots.forEach(e=>{t?e.addEventListener("slotchange",this.__onMutation):e.removeEventListener("slotchange",this.__onMutation)})}__onMutation(){let t=!this.__currentColumns;this.__currentColumns||=[];let e=r.getColumns(this.__host),i=e.filter(l=>!this.__currentColumns.includes(l)),s=this.__currentColumns.filter(l=>!e.includes(l)),o=this.__currentColumns.some((l,a)=>l!==e[a]);this.__currentColumns=e,this.__toggleSlotChangeListeners(!1),this.__currentSlots=[...this.__host.children].filter(l=>l instanceof HTMLSlotElement),this.__toggleSlotChangeListeners(!0),(t||i.length||s.length||o)&&this.__callback(i,s)}static __isColumnElement(t){return t.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(t.localName)}static getColumns(t){let e=[],i=t._isColumnElement||r.__isColumnElement;return[...t.children].forEach(s=>{i(s)?e.push(s):s instanceof HTMLSlotElement&&[...s.assignedElements({flatten:!0})].filter(o=>i(o)).forEach(o=>e.push(o))}),e}};var Ys=r=>class extends r{#e;static get properties(){return{resizable:{type:Boolean,sync:!0,value(){if(this.localName==="vaadin-grid-column-group")return;let e=this.parentNode;return e?.localName==="vaadin-grid-column-group"&&e.resizable||!1}},frozen:{type:Boolean,value:!1,sync:!0},frozenToEnd:{type:Boolean,value:!1,sync:!0},rowHeader:{type:Boolean,value:!1,sync:!0},hidden:{type:Boolean,value:!1,sync:!0},header:{type:String,sync:!0},textAlign:{type:String,sync:!0},headerPartName:{type:String,sync:!0},footerPartName:{type:String,sync:!0},_lastFrozen:{type:Boolean,value:!1,sync:!0},_bodyContentHidden:{type:Boolean,value:!1},_firstFrozenToEnd:{type:Boolean,value:!1,sync:!0},_order:{type:Number,sync:!0},_reorderStatus:{type:Boolean,sync:!0},_emptyCells:Array,_headerCell:{type:Object,sync:!0},_footerCell:{type:Object,sync:!0},_grid:Object,__initialized:{type:Boolean,value:!0},headerRenderer:{type:Function,sync:!0},_headerRenderer:{type:Function,computed:"_computeHeaderRenderer(headerRenderer, header, __initialized)"},footerRenderer:{type:Function,sync:!0},_footerRenderer:{type:Function,computed:"_computeFooterRenderer(footerRenderer, __initialized)"}}}static get observers(){return["_widthChanged(width, _cells)","_frozenChanged(frozen, _headerCell, _footerCell, _cells)","_frozenToEndChanged(frozenToEnd, _headerCell, _footerCell, _cells)","_flexGrowChanged(flexGrow, _cells)","_textAlignChanged(textAlign)","_lastFrozenChanged(_lastFrozen)","_firstFrozenToEndChanged(_firstFrozenToEnd)","_onRendererOrBindingChanged(_renderer, _cells, _bodyContentHidden, path)","_onHeaderRendererOrBindingChanged(_headerRenderer, _headerCell, path, header)","_onFooterRendererOrBindingChanged(_footerRenderer, _footerCell)","_resizableChanged(resizable)","_reorderStatusChanged(_reorderStatus, _headerCell, _footerCell, _cells)","_hiddenChanged(hidden, _headerCell, _footerCell, _cells)","_rowHeaderChanged(rowHeader, _cells)","__headerFooterPartNameChanged(headerPartName, footerPartName)"]}get _grid(){return this.#e??=this._findHostGrid(),this.#e}get _allCells(){return[].concat(this._cells||[]).concat(this._emptyCells||[]).concat(this._headerCell).concat(this._footerCell).filter(e=>e)}constructor(){super(),this._id=le()}disconnectedCallback(){super.disconnectedCallback(),this.#e=void 0}_findHostGrid(){let e=this;for(;e&&!/^vaadin.*grid(-pro)?$/u.test(e.localName);)e=e.assignedSlot?e.assignedSlot.parentNode:e.parentNode;return e||void 0}_renderHeaderAndFooter(){this._renderHeaderCellContent(this._headerRenderer,this._headerCell),this._renderFooterCellContent(this._footerRenderer,this._footerCell)}_flexGrowChanged(e){this.parentElement?._columnPropChanged?.("flexGrow"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(i=>{i.style.flexGrow=e})}_widthChanged(e){this.parentElement?._columnPropChanged?.("width"),this._grid?.__scheduleRenderHeaderFooter?.(),this._cells?.forEach(i=>{i.style.width=e})}_frozenChanged(e){this.parentElement?._columnPropChanged?.("frozen",e),this._allCells.forEach(i=>{qe(i,"frozen",e)}),this._grid?._frozenCellsChanged?.()}_frozenToEndChanged(e){this.parentElement?._columnPropChanged?.("frozenToEnd",e),this._allCells.forEach(i=>{this._grid&&i.parentElement===this._grid.$.sizer||qe(i,"frozen-to-end",e)}),this._grid?._frozenCellsChanged?.()}_lastFrozenChanged(e){this._allCells.forEach(i=>{qe(i,"last-frozen",e)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._lastFrozen=e)}_firstFrozenToEndChanged(e){this._allCells.forEach(i=>{this._grid&&i.parentElement===this._grid.$.sizer||qe(i,"first-frozen-to-end",e)}),this.parentElement&&this.parentElement._columnPropChanged&&(this.parentElement._firstFrozenToEnd=e)}_rowHeaderChanged(e,i){i?.forEach(s=>{s.setAttribute("role",e?"rowheader":"gridcell")})}_generateHeader(e){return e.substr(e.lastIndexOf(".")+1).replace(/([A-Z])/gu,"-$1").toLowerCase().replace(/-/gu," ").replace(/^./u,i=>i.toUpperCase())}_reorderStatusChanged(e){let i=this.__previousReorderStatus,s=i?`reorder-${i}-cell`:"",o=`reorder-${e}-cell`;this._allCells.forEach(n=>{qe(n,"reorder-status",e,o,s)}),this.__previousReorderStatus=e}_resizableChanged(e){e!==void 0&&this._grid?.__scheduleRenderHeaderFooter?.()}_textAlignChanged(e){e!==void 0&&(this._grid?.__scheduleRenderHeaderFooter?.(),this._grid?.__scheduleRenderBody?.())}_hiddenChanged(e){this.parentElement?._columnPropChanged?.("hidden",e),!!e!=!!this._previousHidden&&this._grid&&(this._grid._debouncerHiddenChanged=g.debounce(this._grid._debouncerHiddenChanged,B,()=>{this._grid?._renderColumnTree?.()}),this._grid._debounceUpdateFrozenColumn?.(),this._grid._resetKeyboardNavigation?.()),this._previousHidden=e}_runRenderer(e,i,s){let o=s?.item&&!i.parentElement.hidden;if(!(o||e===this._headerRenderer||e===this._footerRenderer))return;let l=[i._content,this];o&&l.push(s),e.apply(this,l)}__renderCellsContent(e,i){this.hidden||!this._grid||i.forEach(s=>{if(!s.parentElement)return;let o=this._grid.__getRowModel(s.parentElement);e&&(s._renderer!==e&&this._clearCellContent(s),s._renderer=e,this._runRenderer(e,s,o))})}_clearCellContent(e){e._content.innerHTML="",delete e._content._$litPart$}_renderHeaderCellContent(e,i){!i||!e||(this.__renderCellsContent(e,[i]),this._grid?.__scheduleRenderHeaderFooter?.(),this._grid?.__scheduleRenderBody?.())}_onHeaderRendererOrBindingChanged(e,i,...s){this._renderHeaderCellContent(e,i)}__headerFooterPartNameChanged(){this._grid?.__scheduleRenderHeaderFooter?.()}_renderBodyCellsContent(e,i){!i||!e||this.__renderCellsContent(e,i)}_onRendererOrBindingChanged(e,i,...s){this._renderBodyCellsContent(e,i)}_renderFooterCellContent(e,i){!i||!e||(this.__renderCellsContent(e,[i]),this._grid?.__scheduleRenderHeaderFooter?.())}_onFooterRendererOrBindingChanged(e,i){this._renderFooterCellContent(e,i)}__setTextContent(e,i){e.textContent!==i&&(e.textContent=i)}__textHeaderRenderer(){this.__setTextContent(this._headerCell._content,this.header)}_defaultHeaderRenderer(){this.path&&this.__setTextContent(this._headerCell._content,this._generateHeader(this.path))}_defaultRenderer(e,i,{item:s}){this.path&&this.__setTextContent(e,ye(this.path,s))}_defaultFooterRenderer(){}_computeHeaderRenderer(e,i){return e||(i!=null?this.__textHeaderRenderer:this._defaultHeaderRenderer)}_computeRenderer(e){return e||this._defaultRenderer}_computeFooterRenderer(e){return e||this._defaultFooterRenderer}},Zs=r=>class extends Ys(G(r)){static get properties(){return{width:{type:String,value:"100px",sync:!0},flexGrow:{type:Number,value:1,sync:!0},renderer:{type:Function,sync:!0},_renderer:{type:Function,computed:"_computeRenderer(renderer, __initialized)"},path:{type:String,sync:!0},autoWidth:{type:Boolean,value:!1},_focusButtonMode:{type:Boolean,value:!1},_cells:{type:Array}}}_widthChanged(t){if(t==null){this.width=this.constructor.elementProperties.get("width").value;return}super._widthChanged(t)}};var pr=class extends Zs(S(y)){static get is(){return"vaadin-grid-column"}};C(pr);var k=r=>r??p;var Qs=v`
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
`;var Js=navigator.userAgent.match(/iP(?:hone|ad;(?: U;)? CPU) OS (\d+)/u),Ra=Js&&Js[1]>=8,eo=3,to={_ratio:.5,_scrollerPaddingTop:0,_scrollPosition:0,_physicalSize:0,_physicalAverage:0,_physicalAverageCount:0,_physicalTop:0,_virtualCount:0,_estScrollHeight:0,_scrollHeight:0,_viewportHeight:0,_viewportWidth:0,_physicalItems:null,_physicalSizes:null,_firstVisibleIndexVal:null,_lastVisibleIndexVal:null,_maxPages:2,_templateCost:0,get _physicalBottom(){return this._physicalTop+this._physicalSize},get _scrollBottom(){return this._scrollPosition+this._viewportHeight},get _virtualEnd(){return this._virtualStart+this._physicalCount-1},get _hiddenContentSize(){return this._physicalSize-this._viewportHeight},get _maxScrollTop(){return this._estScrollHeight-this._viewportHeight+this._scrollOffset},get _maxVirtualStart(){let r=this._virtualCount;return Math.max(0,r-this._physicalCount)},get _virtualStart(){return this._virtualStartVal||0},set _virtualStart(r){r=this._clamp(r,0,this._maxVirtualStart),this._virtualStartVal=r},get _physicalStart(){return this._physicalStartVal||0},set _physicalStart(r){r%=this._physicalCount,r<0&&(r=this._physicalCount+r),this._physicalStartVal=r},get _physicalEnd(){return(this._physicalStart+this._physicalCount-1)%this._physicalCount},get _physicalCount(){return this._physicalCountVal||0},set _physicalCount(r){this._physicalCountVal=r},get _optPhysicalSize(){return this._viewportHeight===0?1/0:this._viewportHeight*this._maxPages},get _isVisible(){return!!(this.offsetWidth||this.offsetHeight)},get firstVisibleIndex(){let r=this._firstVisibleIndexVal;if(r==null){let t=this._physicalTop+this._scrollOffset;r=this._iterateItems((e,i)=>{if(t+=this._getPhysicalSizeIncrement(e),t>this._scrollPosition)return i})||0,this._firstVisibleIndexVal=r}return r},get lastVisibleIndex(){let r=this._lastVisibleIndexVal;if(r==null){let t=this._physicalTop+this._scrollOffset;this._iterateItems((e,i)=>{t<this._scrollBottom&&(r=i),t+=this._getPhysicalSizeIncrement(e)}),this._lastVisibleIndexVal=r}return r},get _scrollOffset(){return this._scrollerPaddingTop+this.scrollOffset},_scrollHandler(){let r=Math.max(0,Math.min(this._maxScrollTop,this._scrollTop)),t=r-this._scrollPosition,e=t>=0;if(this._scrollPosition=r,this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,Math.abs(t)>this._physicalSize&&this._physicalSize>0){t-=this._scrollOffset;let i=Math.round(t/this._physicalAverage);this._virtualStart+=i,this._physicalStart+=i,this._physicalTop=Math.min(Math.floor(this._virtualStart)*this._physicalAverage,this._scrollPosition),this._update()}else if(this._physicalCount>0){let i=this._getReusables(e);e?(this._physicalTop=i.physicalTop,this._virtualStart+=i.indexes.length,this._physicalStart+=i.indexes.length):(this._virtualStart-=i.indexes.length,this._physicalStart-=i.indexes.length),this._update(i.indexes,e?null:i.indexes),this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,0),$)}},_getReusables(r){let t,e,i,s=[],o=this._hiddenContentSize*this._ratio,n=this._virtualStart,l=this._virtualEnd,a=this._physicalCount,d=this._physicalTop+this._scrollOffset,c=this._physicalBottom+this._scrollOffset,h=this._scrollPosition,u=this._scrollBottom;for(r?(t=this._physicalStart,e=h-d):(t=this._physicalEnd,e=c-u);i=this._getPhysicalSizeIncrement(t),e-=i,!(s.length>=a||e<=o);)if(r){if(l+s.length+1>=this._virtualCount||d+i>=h-this._scrollOffset)break;s.push(t),d+=i,t=(t+1)%a}else{if(n-s.length<=0||d+this._physicalSize-i<=u)break;s.push(t),d-=i,t=t===0?a-1:t-1}return{indexes:s,physicalTop:d-this._scrollOffset}},_update(r,t){if(!(r&&r.length===0||this._physicalCount===0)){if(this._assignModels(r),this._updateMetrics(r),t)for(;t.length;){let e=t.pop();this._physicalTop-=this._getPhysicalSizeIncrement(e)}this._positionItems(),this._updateScrollerSize()}},_isClientFull(){return this._scrollBottom!==0&&this._physicalBottom-1>=this._scrollBottom&&this._physicalTop<=this._scrollPosition},_increasePoolIfNeeded(r){let e=this._clamp(this._physicalCount+r,eo,this._virtualCount-this._virtualStart)-this._physicalCount,i=Math.round(this._physicalCount*.5);if(!(e<0)){if(e>0){let s=window.performance.now();[].push.apply(this._physicalItems,this._createPool(e));for(let o=0;o<e;o++)this._physicalSizes.push(0);this._physicalCount+=e,this._physicalStart>this._physicalEnd&&this._isIndexRendered(this._focusedVirtualIndex)&&this._getPhysicalIndex(this._focusedVirtualIndex)<this._physicalEnd&&(this._physicalStart+=e),this._update(),this._templateCost=(window.performance.now()-s)/e,i=Math.round(this._physicalCount*.5)}this._virtualEnd>=this._virtualCount-1||i===0||(this._isClientFull()?this._physicalSize<this._optPhysicalSize&&this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,this._clamp(Math.round(50/this._templateCost),1,i)),It):this._debounce("_increasePoolIfNeeded",this._increasePoolIfNeeded.bind(this,i),$))}},_render(){if(!(!this.isAttached||!this._isVisible))if(this._physicalCount!==0){let r=this._getReusables(!0);this._physicalTop=r.physicalTop,this._virtualStart+=r.indexes.length,this._physicalStart+=r.indexes.length,this._update(r.indexes),this._update(),this._increasePoolIfNeeded(0)}else this._virtualCount>0&&(this.updateViewportBoundaries(),this._increasePoolIfNeeded(eo))},_itemsChanged(r){r.path==="items"&&(this._virtualStart=0,this._physicalTop=0,this._virtualCount=this.items?this.items.length:0,this._physicalIndexForKey={},this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._physicalItems||(this._physicalItems=[]),this._physicalSizes||(this._physicalSizes=[]),this._physicalStart=0,this._scrollTop>this._scrollOffset&&this._resetScrollPosition(0),this._debounce("_render",this._render,B))},_iterateItems(r,t){let e,i,s,o;if(arguments.length===2&&t){for(o=0;o<t.length;o++)if(e=t[o],i=this._computeVidx(e),(s=r.call(this,e,i))!=null)return s}else{for(e=this._physicalStart,i=this._virtualStart;e<this._physicalCount;e++,i++)if((s=r.call(this,e,i))!=null)return s;for(e=0;e<this._physicalStart;e++,i++)if((s=r.call(this,e,i))!=null)return s}},_computeVidx(r){return r>=this._physicalStart?this._virtualStart+(r-this._physicalStart):this._virtualStart+(this._physicalCount-this._physicalStart)+r},_positionItems(){this._adjustScrollPosition();let r=this._physicalTop;this._iterateItems(t=>{this.translate3d(0,`${r}px`,0,this._physicalItems[t]),r+=this._physicalSizes[t]})},_getPhysicalSizeIncrement(r){return this._physicalSizes[r]},_adjustScrollPosition(){let r=this._virtualStart===0?this._physicalTop:Math.min(this._scrollPosition+this._physicalTop,0);if(r!==0){this._physicalTop-=r;let t=this._scrollPosition;!Ra&&t>0&&this._resetScrollPosition(t-r)}},_resetScrollPosition(r){this.scrollTarget&&r>=0&&(this._scrollTop=r,this._scrollPosition=this._scrollTop)},_updateScrollerSize(r){let t=this._physicalBottom+Math.max(this._virtualCount-this._physicalCount-this._virtualStart,0)*this._physicalAverage;this._estScrollHeight=t,(r||this._scrollHeight===0||this._scrollPosition>=t-this._physicalSize||Math.abs(t-this._scrollHeight)>=this._viewportHeight)&&(this.$.items.style.height=`${t}px`,this._scrollHeight=t)},scrollToIndex(r){if(typeof r!="number"||r<0||r>this.items.length-1||(be(),this._physicalCount===0))return;r=this._clamp(r,0,this._virtualCount-1),(!this._isIndexRendered(r)||r>=this._maxVirtualStart)&&(this._virtualStart=r-1),this._assignModels(),this._updateMetrics(),this._physicalTop=this._virtualStart*this._physicalAverage;let t=this._physicalStart,e=this._virtualStart,i=0,s=this._hiddenContentSize;for(;e<r&&i<=s;)i+=this._getPhysicalSizeIncrement(t),t=(t+1)%this._physicalCount,e+=1;this._updateScrollerSize(!0),this._positionItems(),this._resetScrollPosition(this._physicalTop+this._scrollOffset+i),this._increasePoolIfNeeded(0),this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null},_resetAverage(){this._physicalAverage=0,this._physicalAverageCount=0},_resizeHandler(){this._debounce("_render",()=>{this._firstVisibleIndexVal=null,this._lastVisibleIndexVal=null,this._isVisible?(this.updateViewportBoundaries(),this.toggleScrollListener(!0),this._resetAverage(),this._render()):this.toggleScrollListener(!1)},B)},_isIndexRendered(r){return r>=this._virtualStart&&r<=this._virtualEnd},_getPhysicalIndex(r){return(this._physicalStart+(r-this._virtualStart))%this._physicalCount},_clamp(r,t,e){return Math.min(e,Math.max(t,r))},_debounce(r,t,e){this._debouncers||(this._debouncers={}),this._debouncers[r]=g.debounce(this._debouncers[r],e,t.bind(this)),kt(this._debouncers[r])}};var Oa=1e5,fr=1e3,ot=class{constructor({createElements:t,updateElement:e,scrollTarget:i,scrollContainer:s,reorderElements:o,elementsContainer:n,__disableHeightPlaceholder:l}){this.isAttached=!0,this._vidxOffset=0,this.createElements=t,this.updateElement=e,this.scrollTarget=i,this.scrollContainer=s,this.reorderElements=o,this.elementsContainer=n||s,this.__disableHeightPlaceholder=l??!1,this._maxPages=1.3,this.__placeholderHeight=200,this.__elementHeightQueue=Array(10),this.timeouts={SCROLL_REORDER:500,PREVENT_OVERSCROLL:500,FIX_INVALID_ITEM_POSITIONING:100},this.__resizeObserver=new ResizeObserver(()=>this._resizeHandler()),getComputedStyle(this.scrollTarget).overflow==="visible"&&(this.scrollTarget.style.overflow="auto"),getComputedStyle(this.scrollContainer).position==="static"&&(this.scrollContainer.style.position="relative"),this.__resizeObserver.observe(this.scrollTarget),this.scrollTarget.addEventListener("scroll",()=>this._scrollHandler()),new ResizeObserver(([{contentRect:d}])=>{let c=d.width===0&&d.height===0;!c&&this.__scrollTargetHidden&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition),this.__scrollTargetHidden=c}).observe(this.scrollTarget),this.elementsContainer.addEventListener("focusin",()=>this.__onElementFocused()),this.reorderElements&&(this.scrollTarget.addEventListener("mousedown",d=>{d.target===this.scrollTarget&&(this.__mouseDown=!0)}),this.scrollTarget.addEventListener("mouseup",()=>{this.__mouseDown=!1,this.__pendingReorder&&this.__reorderElements()}))}get scrollOffset(){return 0}get adjustedFirstVisibleIndex(){return this.firstVisibleIndex+this._vidxOffset}get adjustedLastVisibleIndex(){return this.lastVisibleIndex+this._vidxOffset}get _maxVirtualIndexOffset(){return this.size-this._virtualCount}__hasPlaceholders(){return this.__getVisibleElements().some(t=>t.__virtualizerPlaceholder)}scrollToIndex(t){if(typeof t!="number"||isNaN(t)||this.size===0||!this.scrollTarget.offsetHeight)return;delete this.__pendingScrollToIndex,this._physicalCount<=3&&this.flush(),t=this._clamp(t,0,this.size-1);let e=this.__getVisibleElements().length,i=Math.floor(t/this.size*this._virtualCount);this._virtualCount-i<e?(i=this._virtualCount-(this.size-t),this._vidxOffset=this._maxVirtualIndexOffset):i<e?t<fr?(i=t,this._vidxOffset=0):(i=fr,this._vidxOffset=t-i):this._vidxOffset=t-i,this.__skipNextVirtualIndexAdjust=!0,super.scrollToIndex(i),this.adjustedFirstVisibleIndex!==t&&this._scrollTop<this._maxScrollTop&&(this._scrollTop-=this.__getIndexScrollOffset(t)||0),this._scrollHandler(),this.__hasPlaceholders()&&(this.__pendingScrollToIndex=t)}flush(){this.scrollTarget.offsetHeight!==0&&(this._resizeHandler(),be(),this._scrollHandler(),this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.flush(),this.__scrollReorderDebouncer&&this.__scrollReorderDebouncer.flush())}hostConnected(){this.scrollTarget.offsetParent&&this.scrollTarget.scrollTop!==this._scrollPosition&&(this.scrollTarget.scrollTop=this._scrollPosition)}update(t=0,e=this.size-1){let i=[];this.__getVisibleElements().forEach(s=>{s.__virtualIndex>=t&&s.__virtualIndex<=e&&(this.__updateElement(s,s.__virtualIndex,!0),i.push(s))}),this.__afterElementsUpdated(i)}_updateMetrics(t){be();let e=0,i=0,s=this._physicalAverageCount,o=this._physicalAverage;this._iterateItems((n,l)=>{i+=this._physicalSizes[n];let a=this._physicalSizes[n];this._physicalSizes[n]=Math.ceil(this.__getBorderBoxHeight(this._physicalItems[n])),this._physicalSizes[n]!==a&&(this.__resizeObserver.unobserve(this._physicalItems[n]),this.__resizeObserver.observe(this._physicalItems[n],{box:"border-box"})),e+=this._physicalSizes[n],this._physicalAverageCount+=this._physicalSizes[n]?1:0},t),this._physicalSize=this._physicalSize+e-i,this._physicalAverageCount!==s&&(this._physicalAverage=Math.round((o*s+e)/this._physicalAverageCount))}__getBorderBoxHeight(t){let e=getComputedStyle(t),i=parseFloat(e.height)||0;if(e.boxSizing==="border-box")return i;let s=parseFloat(e.paddingBottom)||0,o=parseFloat(e.paddingTop)||0,n=parseFloat(e.borderBottomWidth)||0,l=parseFloat(e.borderTopWidth)||0;return i+s+o+n+l}__updateElement(t,e,i){t.__virtualizerPlaceholder&&(t.style.paddingTop="",t.style.opacity="",t.__virtualizerPlaceholder=!1),!this.__preventElementUpdates&&(t.__lastUpdatedIndex!==e||i)&&(this.updateElement(t,e),t.__lastUpdatedIndex=e)}__afterElementsUpdated(t){this.__disableHeightPlaceholder||t.forEach(e=>{let i=e.offsetHeight;if(i===0)e.style.paddingTop=`${this.__placeholderHeight}px`,e.style.opacity="0",e.__virtualizerPlaceholder=!0,this.__placeholderClearDebouncer=g.debounce(this.__placeholderClearDebouncer,B,()=>this._resizeHandler());else{this.__elementHeightQueue.push(i),this.__elementHeightQueue.shift();let s=this.__elementHeightQueue.filter(o=>o!==void 0);this.__placeholderHeight=Math.round(s.reduce((o,n)=>o+n,0)/s.length)}}),this.__pendingScrollToIndex!==void 0&&!this.__hasPlaceholders()&&this.scrollToIndex(this.__pendingScrollToIndex)}__getIndexScrollOffset(t){let e=this.__getVisibleElements().find(i=>i.__virtualIndex===t);return e?this.scrollTarget.getBoundingClientRect().top-e.getBoundingClientRect().top:void 0}__restoreScrollOffset(t,e){let i=this.__getIndexScrollOffset(t);e!==void 0&&i!==void 0&&(this._scrollTop+=e-i)}get size(){return this.__size}set size(t){if(t===this.size)return;this.__fixInvalidItemPositioningDebouncer&&this.__fixInvalidItemPositioningDebouncer.cancel(),this._debouncers&&this._debouncers._increasePoolIfNeeded&&this._debouncers._increasePoolIfNeeded.cancel();let e=t>0&&this._scrollTop>0,i,s;e&&(i=this.adjustedFirstVisibleIndex,s=this.__getIndexScrollOffset(i)),this.__size=t,this.__preventElementUpdates=e,this._itemsChanged({path:"items"}),be(),e&&(i=Math.min(i,t-1),this.scrollToIndex(i),this.__restoreScrollOffset(i,s)),this.__preventElementUpdates=!1,this._isVisible||this._assignModels(),this.elementsContainer.children.length||requestAnimationFrame(()=>this._resizeHandler()),this._updateScrollerSize(!0),this._resizeHandler(),be(),this._debounce("_update",this._update,$)}get _scrollTop(){return this.scrollTarget.scrollTop}set _scrollTop(t){this.scrollTarget.scrollTop=t}get items(){return{length:Math.min(this.size,Oa)}}get offsetHeight(){return this.scrollTarget.offsetHeight}get $(){return{items:this.scrollContainer}}updateViewportBoundaries(){this._scrollerPaddingTop=parseInt(window.getComputedStyle(this.scrollTarget)["padding-top"],10),this._viewportHeight=this.scrollTarget.offsetHeight}_createPool(t){let e=this.createElements(t),i=document.createDocumentFragment();return e.forEach(s=>{s.style.position="absolute",i.appendChild(s),this.__resizeObserver.observe(s,{box:"border-box"})}),this.elementsContainer.appendChild(i),e}_assignModels(t){let e=[];this._iterateItems((i,s)=>{let o=this._physicalItems[i];o.hidden=s>=this.size,o.hidden?delete o.__lastUpdatedIndex:(o.__virtualIndex=s+(this._vidxOffset||0),this.__updateElement(o,o.__virtualIndex),e.push(o))},t),this.__afterElementsUpdated(e)}_isClientFull(){return setTimeout(()=>{this.__clientFull=!0}),this.__clientFull||super._isClientFull()}translate3d(t,e,i,s){s.style.transform=`translateY(${e})`}toggleScrollListener(){}__getFocusedElement(){return this.__getVisibleElements().find(t=>t.matches(":focus-within"))}__nextFocusableSiblingMissing(t,e){return e.indexOf(t)===e.length-1&&this.size>t.__virtualIndex+1}__previousFocusableSiblingMissing(t,e){return e.indexOf(t)===0&&t.__virtualIndex>0}__onElementFocused(){if(!this.reorderElements)return;let t=this.__getFocusedElement();if(!t)return;let e=this.__getVisibleElements();(this.__previousFocusableSiblingMissing(t,e)||this.__nextFocusableSiblingMissing(t,e))&&this.flush();let i=this.__getVisibleElements();this.__nextFocusableSiblingMissing(t,i)?(this._scrollTop+=Math.ceil(t.getBoundingClientRect().bottom)-Math.floor(this.scrollTarget.getBoundingClientRect().bottom-1),this.flush()):this.__previousFocusableSiblingMissing(t,i)&&(this._scrollTop-=Math.ceil(this.scrollTarget.getBoundingClientRect().top+1)-Math.floor(t.getBoundingClientRect().top),this.flush())}_scrollHandler(){if(this.scrollTarget.offsetHeight===0)return;this._adjustVirtualIndexOffset(this._scrollTop-this._scrollPosition);let t=this._scrollTop-this._scrollPosition;if(super._scrollHandler(),this._physicalCount!==0){let e=t>=0,i=this._getReusables(!e);i.indexes.length&&(this._physicalTop=i.physicalTop,e?(this._virtualStart-=i.indexes.length,this._physicalStart-=i.indexes.length):(this._virtualStart+=i.indexes.length,this._physicalStart+=i.indexes.length),this._resizeHandler())}t&&(this.__fixInvalidItemPositioningDebouncer=g.debounce(this.__fixInvalidItemPositioningDebouncer,L.after(this.timeouts.FIX_INVALID_ITEM_POSITIONING),()=>this.__fixInvalidItemPositioning()),this.__overscrollDebouncer?.isActive()||(this.scrollTarget.style.overscrollBehavior="none"),this.__overscrollDebouncer=g.debounce(this.__overscrollDebouncer,L.after(this.timeouts.PREVENT_OVERSCROLL),()=>{this.scrollTarget.style.overscrollBehavior=null})),this.reorderElements&&(this.__scrollReorderDebouncer=g.debounce(this.__scrollReorderDebouncer,L.after(this.timeouts.SCROLL_REORDER),()=>this.__reorderElements())),this._scrollPosition===0&&this.firstVisibleIndex!==0&&Math.abs(t)>0&&this.scrollToIndex(0)}_resizeHandler(){super._resizeHandler();let t=this.adjustedLastVisibleIndex===this.size-1,e=this._physicalTop-this._scrollPosition;if(t&&e>0){let i=Math.ceil(e/this._physicalAverage);this._virtualStart=Math.max(0,this._virtualStart-i),this._physicalStart=Math.max(0,this._physicalStart-i),super.scrollToIndex(this._virtualCount-1),this.scrollTarget.scrollTop=this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight}}__fixInvalidItemPositioning(){if(!this.scrollTarget.isConnected)return;let t=this._physicalTop>this._scrollTop,e=this._physicalBottom<this._scrollBottom,i=this.adjustedFirstVisibleIndex===0,s=this.adjustedLastVisibleIndex===this.size-1;if(t&&!i||e&&!s){let o=e,n=this._ratio;this._ratio=0,this._scrollPosition=this._scrollTop+(o?-1:1),this._scrollHandler(),this._ratio=n}}_increasePoolIfNeeded(t){if(this._physicalCount>2&&this._physicalAverage>0&&t>0){let i=Math.ceil(this._optPhysicalSize/this._physicalAverage)-this._physicalCount;super._increasePoolIfNeeded(Math.max(t,Math.min(100,i)))}else super._increasePoolIfNeeded(t)}get _optPhysicalSize(){let t=super._optPhysicalSize;return t<=0||this.__hasPlaceholders()?t:t+this.__getItemHeightBuffer()}__getItemHeightBuffer(){if(this._physicalCount===0)return 0;let t=Math.ceil(this._viewportHeight*(this._maxPages-1)/2),e=Math.max(...this._physicalSizes);return e>Math.min(...this._physicalSizes)?Math.max(0,e-t):0}__getVisibleElements(){return Array.from(this.elementsContainer.children).filter(t=>!t.hidden)}__reorderElements(){if(this.__mouseDown){this.__pendingReorder=!0;return}this.__pendingReorder=!1;let t=this._virtualStart+(this._vidxOffset||0),e=this.__getVisibleElements(),i=this.__getFocusedElement()||e[0];if(!i)return;let s=i.__virtualIndex-t,o=e.indexOf(i)-s;if(o>0)for(let n=0;n<o;n++)this.elementsContainer.appendChild(e[n]);else if(o<0)for(let n=e.length+o;n<e.length;n++)this.elementsContainer.insertBefore(e[n],e[0]);if(oe){let{transform:n}=this.scrollTarget.style;this.scrollTarget.style.transform="translateZ(0)",setTimeout(()=>{this.scrollTarget.style.transform=n})}}_adjustVirtualIndexOffset(t){let e=this._maxVirtualIndexOffset;if(this._virtualCount>=this.size)this._vidxOffset=0;else if(this.__skipNextVirtualIndexAdjust)this.__skipNextVirtualIndexAdjust=!1;else if(Math.abs(t)>1e4){let i=this._scrollTop/(this.scrollTarget.scrollHeight-this.scrollTarget.clientHeight);this._vidxOffset=Math.round(i*e)}else{let i=this._vidxOffset,s=fr,o=100,n,l,a=()=>{n=this.adjustedFirstVisibleIndex,l=this.__getIndexScrollOffset(n)};this._scrollTop===0?i!==0&&(a(),this._vidxOffset=0,super.scrollToIndex(0)):this.firstVisibleIndex<s&&this._vidxOffset>0&&(a(),this._vidxOffset-=Math.min(this._vidxOffset,o),super.scrollToIndex(this.firstVisibleIndex+(i-this._vidxOffset))),this._scrollTop>=this._maxScrollTop&&this._maxScrollTop>0?i!==e&&(a(),this._vidxOffset=e,super.scrollToIndex(this._virtualCount-1)):this.firstVisibleIndex>this._virtualCount-s&&this._vidxOffset<e&&(a(),this._vidxOffset+=Math.min(e-this._vidxOffset,o),super.scrollToIndex(this.firstVisibleIndex-(this._vidxOffset-i))),n!==void 0&&this.__restoreScrollOffset(n,l)}}};Object.setPrototypeOf(ot.prototype,to);var qt=class{constructor(t){this.__adapter=new ot(t)}get firstVisibleIndex(){return this.__adapter.adjustedFirstVisibleIndex}get lastVisibleIndex(){return this.__adapter.adjustedLastVisibleIndex}get size(){return this.__adapter.size}set size(t){this.__adapter.size=t}scrollToIndex(t){this.__adapter.scrollToIndex(t)}update(t=0,e=this.size-1){this.__adapter.update(t,e)}flush(){this.__adapter.flush()}hostConnected(){this.__adapter.hostConnected()}};var{I:Da}=rs,io=r=>r;var so={HTML:1,SVG:2,MATHML:3},nt=(r,t)=>t===void 0?r?._$litType$!==void 0:r?._$litType$===t,oo=r=>r?._$litType$?.h!=null;var no=r=>r.strings===void 0,ro=()=>document.createComment(""),re=(r,t,e)=>{let i=r._$AA.parentNode,s=t===void 0?r._$AB:t._$AA;if(e===void 0){let o=i.insertBefore(ro(),s),n=i.insertBefore(ro(),s);e=new Da(o,n,r,r.options)}else{let o=e._$AB.nextSibling,n=e._$AM,l=n!==r;if(l){let a;e._$AQ?.(r),e._$AM=r,e._$AP!==void 0&&(a=r._$AU)!==n._$AU&&e._$AP(a)}if(o!==s||l){let a=e._$AA;for(;a!==o;){let d=io(a).nextSibling;io(i).insertBefore(a,s),a=d}}}return e},de=(r,t,e=r)=>(r._$AI(t,e),r),La={},at=(r,t=La)=>r._$AH=t,lt=r=>r._$AH,Gt=r=>{r._$AR(),r._$AA.remove()},ao=r=>{r._$AR()};var lo=r=>oo(r)?r._$litType$.h:r.strings,he=w(class extends M{constructor(r){super(r),this.et=new WeakMap}render(r){return[r]}update(r,[t]){let e=nt(this.it)?lo(this.it):null,i=nt(t)?lo(t):null;if(e!==null&&(i===null||e!==i)){let s=lt(r).pop(),o=this.et.get(e);if(o===void 0){let n=document.createDocumentFragment();o=W(p,n),o.setConnected(!1),this.et.set(e,o)}at(o,[s]),re(o,void 0,s)}if(i!==null){if(e===null||e!==i){let s=this.et.get(i);if(s!==void 0){let o=lt(s).pop();ao(r),re(r,void 0,o),at(r,[o])}}this.it=t}else this.it=void 0;return this.render(t)}});var ho=(r,t,e)=>{let i=new Map;for(let s=t;s<=e;s++)i.set(r[s],s);return i},Ge=w(class extends M{constructor(r){if(super(r),r.type!==F.CHILD)throw Error("repeat() can only be used in text expressions")}dt(r,t,e){let i;e===void 0?e=t:t!==void 0&&(i=t);let s=[],o=[],n=0;for(let l of r)s[n]=i?i(l,n):n,o[n]=e(l,n),n++;return{values:o,keys:s}}render(r,t,e){return this.dt(r,t,e).values}update(r,[t,e,i]){let s=lt(r),{values:o,keys:n}=this.dt(t,e,i);if(!Array.isArray(s))return this.ut=n,o;let l=this.ut??=[],a=[],d,c,h=0,u=s.length-1,f=0,_=o.length-1;for(;h<=u&&f<=_;)if(s[h]===null)h++;else if(s[u]===null)u--;else if(l[h]===n[f])a[f]=de(s[h],o[f]),h++,f++;else if(l[u]===n[_])a[_]=de(s[u],o[_]),u--,_--;else if(l[h]===n[_])a[_]=de(s[h],o[_]),re(r,a[_+1],s[h]),h++,_--;else if(l[u]===n[f])a[f]=de(s[u],o[f]),re(r,s[h],s[u]),u--,f++;else if(d===void 0&&(d=ho(n,f,_),c=ho(l,h,u)),d.has(l[h]))if(d.has(l[u])){let b=c.get(n[f]),N=b!==void 0?s[b]:null;if(N===null){let R=re(r,s[h]);de(R,o[f]),a[f]=R}else a[f]=de(N,o[f]),re(r,s[h],N),s[b]=null;f++}else Gt(s[u]),u--;else Gt(s[h]),h++;for(;f<=_;){let b=re(r,a[_+1]);de(b,o[f]),a[f++]=b}for(;h<=u;){let b=s[h++];b!==null&&Gt(b)}return this.ut=n,at(r,a),A}});var co="important",Fa=" !"+co,_r=w(class extends M{constructor(r){if(super(r),r.type!==F.ATTRIBUTE||r.name!=="style"||r.strings?.length>2)throw Error("The `styleMap` directive must be used in the `style` attribute and must be the only part in the attribute.")}render(r){return Object.keys(r).reduce((t,e)=>{let i=r[e];return i==null?t:t+`${e=e.includes("-")?e:e.replace(/(?:^(webkit|moz|ms|o)|)(?=[A-Z])/g,"-$&").toLowerCase()}:${i};`},"")}update(r,[t]){let{style:e}=r.element;if(this.ft===void 0)return this.ft=new Set(Object.keys(t)),this.render(t);for(let i of this.ft)t[i]==null&&(this.ft.delete(i),i.includes("-")?e.removeProperty(i):e[i]=null);for(let i in t){let s=t[i];if(s!=null){this.ft.add(i);let o=typeof s=="string"&&s.endsWith(Fa);i.includes("-")||o?e.setProperty(i,o?s.slice(0,-11):s,o?co:""):e[i]=s}}return A}});var mr=class extends M{#e;#t;constructor(t){if(super(t),t.type!==F.ATTRIBUTE||t.name!=="part"||t.strings?.length>2)throw new Error("`partMap()` can only be used in the `part` attribute and must be the only binding in it.")}render(t){return` ${Object.keys(t).filter(e=>t[e]).join(" ")} `}update(t,[e]){if(this.#e===void 0)return this.#e=new Set,t.strings!==void 0&&(this.#t=new Set(t.strings.join(" ").split(/\s/u).filter(s=>s!==""))),Object.keys(e).forEach(s=>{e[s]&&!this.#t?.has(s)&&this.#e.add(s)}),this.render(e);let i=t.element.part;return this.#e.forEach(s=>{Object.hasOwn(e,s)||(i.remove(s),this.#e.delete(s))}),Object.keys(e).forEach(s=>{let o=!!e[s];o!==this.#e.has(s)&&!this.#t?.has(s)&&(o?(i.add(s),this.#e.add(s)):(i.remove(s),this.#e.delete(s)))}),A}},se=w(mr);function Ke(r){return Object.fromEntries((r||"").split(/\s+/u).filter(t=>t!=="").map(t=>[t,!0]))}var dt=(r,t)=>{let e=r._$AN;if(e===void 0)return!1;for(let i of e)i._$AO?.(t,!1),dt(i,t);return!0},Kt=r=>{let t,e;do{if((t=r._$AM)===void 0)break;e=t._$AN,e.delete(r),r=t}while(e?.size===0)},uo=r=>{for(let t;t=r._$AM;r=t){let e=t._$AN;if(e===void 0)t._$AN=e=new Set;else if(e.has(r))break;e.add(r),Ha(t)}};function Na(r){this._$AN!==void 0?(Kt(this),this._$AM=r,uo(this)):this._$AM=r}function Ba(r,t=!1,e=0){let i=this._$AH,s=this._$AN;if(s!==void 0&&s.size!==0)if(t)if(Array.isArray(i))for(let o=e;o<i.length;o++)dt(i[o],!1),Kt(i[o]);else i!=null&&(dt(i,!1),Kt(i));else dt(this,r)}var Ha=r=>{r.type==F.CHILD&&(r._$AP??=Ba,r._$AQ??=Na)},U=class extends M{constructor(){super(...arguments),this._$AN=void 0}_$AT(t,e,i){super._$AT(t,e,i),uo(this),this.isConnected=t._$AU}_$AO(t,e=!0){t!==this.isConnected&&(this.isConnected=t,t?this.reconnected?.():this.disconnected?.()),e&&(dt(this,t),Kt(this))}setValue(t){if(no(this._$Ct))this._$Ct._$AI(t,this);else{let e=[...this._$Ct._$AH];e[this._$Ci]=t,this._$Ct._$AI(e,this,0)}}disconnected(){}reconnected(){}};var gr=new WeakMap,po=w(class extends U{render(r){return p}update(r,[t]){let e=t!==this.G;return e&&this.rt(void 0),(e||this.lt!==this.ct)&&(this.G=t,this.ht=r.options?.host,this.rt(this.ct=r.element)),p}rt(r){if(this.G!==void 0)if(this.isConnected||(r=void 0),typeof this.G=="function"){let t=this.ht??globalThis,e=gr.get(t);e===void 0&&(e=new WeakMap,gr.set(t,e)),e.get(this.G)!==void 0&&this.G.call(this.ht,void 0),e.set(this.G,r),r!==void 0&&this.G.call(this.ht,r)}else this.G.value=r}get lt(){return typeof this.G=="function"?gr.get(this.ht??globalThis)?.get(this.G):this.G?.value}disconnected(){this.lt===this.ct&&this.rt(void 0)}reconnected(){this.rt(this.ct)}});var vr=class extends U{#e;#t;#i=t=>{t&&(this.#e._focusButton=t,this.#e.focus=e=>t.focus(e))};update(t,[e,i,{textAlign:s,focusButton:o}={}]){let n=[e,i,s,o];if(this.#t?.every((a,d)=>a===n[d])&&this.#e._content.parentNode===e)return A;this.#t=n,this.#e=t.parentNode,this.#e._content??=document.createElement("vaadin-grid-cell-content"),this.#e._content.slot=i,this.#e._content.style.textAlign=s??"",e.contains(this.#e._content)||e.appendChild(this.#e._content);let l=m`<slot name="${i}"></slot>`;return o?m`<div role="button" tabindex="-1" ${po(this.#i)}>${l}</div>`:l}disconnected(){this.#e._content?.remove(),this.#t=void 0}},Se=w(vr);function br(r,t,e){return t===e.length-1||r.localName==="vaadin-grid-column-group"}function yr(r,t,e){return r.some(i=>i.hidden||!br(i,t,e)?!1:i.headerRenderer?!0:i.header===null?!1:i.path||i.header!==void 0)}function xr(r,t,e){return r.some(i=>i.hidden||!br(i,t,e)?!1:i.footerRenderer)}var fo=r=>class extends r{__scheduleRenderHeaderFooter(){this.__renderHeaderFooterDebouncer=g.debounce(this.__renderHeaderFooterDebouncer,$,()=>{this.__renderHeaderFooter()})}__renderHeaderFooter(){this.__renderHeaderFooterDebouncer?.cancel();let e=(this._columnTree??[]).map(i=>i.toSorted((s,o)=>s._order-o._order));e.flat().forEach(i=>{i._emptyCells=[]}),this.#e(e),this.#i(e),this._resetKeyboardNavigation(),this.__a11yUpdateGridSize(this._flatSize,this._columnTree,this.__emptyState)}#e(e){let i=this.#o(e,"header");W(i.map(this.#t),this.$.header,{host:this}),this.$.table.toggleAttribute("has-header",!!this.$.header.querySelector("tr:not([hidden])")),this.$.header.querySelectorAll(".header-cell").forEach(s=>{let o=s._column;s.parentElement===this.$.header.lastElementChild||o.localName==="vaadin-grid-column-group"?o._headerCell=s:o._emptyCells.push(s)})}#t=({level:e,cells:i,isLastRow:s,isFirstRow:o,isRowVisible:n})=>{let l={"first-header-row":o,"last-header-row":s};return m`
        <tr
          role="row"
          part="row header-row${se(l)}"
          class="row header-row${V(l)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${Ge(i,({column:a})=>a._id,({column:a,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(a.hidden)return he(p);let u={"first-header-row-cell":o,"last-header-row-cell":s,"first-column-cell":d,"last-column-cell":c},f=h?Ke(a.headerPartName):{};return he(m`
                <th
                  role="columnheader"
                  part="cell header-cell${se({...u,...f})}"
                  class="cell header-cell${V(u)}"
                  style="${_r({width:a.width,"flex-grow":a.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${k(a._colSpan)}"
                  aria-colspan="${k(a._colSpan)}"
                  tabindex="-1"
                  ._column=${a}
                >
                  ${Se(this,`vaadin-grid-header-cell-content-${e}-${a._id}`,{textAlign:a.textAlign})}
                  ${a.resizable?m`<div part="resize-handle" class="resize-handle"></div>`:p}
                </th>
              `)})}
        </tr>
      `};#i(e){let i=this.#o(e,"footer");W(i.map(this.#r),this.$.footer,{host:this}),this.$.table.toggleAttribute("has-footer",!!this.$.footer.querySelector("tr:not([hidden])")),this.$.footer.querySelectorAll(".footer-cell").forEach(s=>{let o=s._column;s.parentElement===this.$.footer.firstElementChild||o.localName==="vaadin-grid-column-group"?o._footerCell=s:o._emptyCells.push(s)})}#r=({level:e,cells:i,isLastRow:s,isFirstRow:o,isRowVisible:n})=>{let l={"first-footer-row":o,"last-footer-row":s};return m`
        <tr
          role="row"
          part="row footer-row${se(l)}"
          class="row footer-row${V(l)}"
          tabindex="-1"
          ?hidden=${!n}
        >
          ${Ge(i,({column:a})=>a._id,({column:a,isFirstCell:d,isLastCell:c,isContentCell:h})=>{if(a.hidden)return he(p);let u={"first-footer-row-cell":o,"last-footer-row-cell":s,"first-column-cell":d,"last-column-cell":c},f=h?Ke(a.footerPartName):{};return he(m`
                <td
                  role="gridcell"
                  part="cell footer-cell${se({...u,...f})}"
                  class="cell footer-cell${V(u)}"
                  style="${_r({width:a.width,"flex-grow":a.flexGrow})}"
                  ?first-column="${d}"
                  ?last-column="${c}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown=${this.__onCellMouseDown}
                  @mouseenter=${this.__onCellMouseEnter}
                  @mouseleave=${this.__onCellMouseLeave}
                  colspan="${k(a._colSpan)}"
                  aria-colspan="${k(a._colSpan)}"
                  tabindex="-1"
                  ._column=${a}
                >
                  ${Se(this,`vaadin-grid-footer-cell-content-${e}-${a._id}`,{textAlign:a.textAlign})}
                </td>
              `)})}
        </tr>
      `};#o(e,i){let s=e.map((n,l)=>{let a=n.filter(d=>!d.hidden);return{level:l,cells:n.map(d=>({column:d,isFirstCell:d===a.at(0),isLastCell:d===a.at(-1),isContentCell:br(d,l,e)})),isRowVisible:i==="header"?yr(n,l,e):xr(n,l,e)}});i==="footer"&&(s=s.toReversed());let o=s.filter(n=>n.isRowVisible);return s.map(n=>({...n,isFirstRow:n===o.at(0),isLastRow:n===o.at(-1)}))}};var _o=r=>class extends r{static get properties(){return{accessibleName:{type:String}}}static get observers(){return["__a11yUpdateGridSize(_flatSize, _columnTree, __emptyState)","__a11yI18nChanged(__effectiveI18n)"]}__a11yI18nChanged(){this.requestContentUpdate(),this.__a11yUpdateSorters()}__a11yGetHeaderRowCount(e){return e.filter(yr).length}__a11yGetFooterRowCount(e){return e.filter(xr).length}__a11yUpdateGridSize(e,i,s){if(e===void 0||i===void 0)return;let o=this.__a11yGetHeaderRowCount(i),n=this.__a11yGetFooterRowCount(i),a=(s?1:e)+o+n;this.$.table.setAttribute("aria-rowcount",a);let d=i.at(-1),c=s?1:a&&d?.length||0;this.$.table.setAttribute("aria-colcount",c),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows()}__a11yUpdateHeaderRows(){this.$.header.querySelectorAll("tr:not([hidden])").forEach((e,i)=>{e.setAttribute("aria-rowindex",i+1)})}__a11yUpdateFooterRows(){let e=this._flatSize||0;this.$.footer.querySelectorAll("tr:not([hidden])").forEach((i,s)=>{i.setAttribute("aria-rowindex",this.__a11yGetHeaderRowCount(this._columnTree)+e+s+1)})}__a11yUpdateRowSelected(e,i){e.setAttribute("aria-selected",!!i),Wt(e,s=>{s.setAttribute("aria-selected",!!i)})}__a11yUpdateRowExpanded(e){let i=Xs(e);this.__isRowExpandable(e)?(e.setAttribute("aria-expanded","false"),i?.setAttribute("aria-expanded","false")):this.__isRowCollapsible(e)?(e.setAttribute("aria-expanded","true"),i?.setAttribute("aria-expanded","true")):(e.removeAttribute("aria-expanded"),i?.removeAttribute("aria-expanded"))}__a11yUpdateSorters(){Array.from(this.querySelectorAll("vaadin-grid-sorter")).forEach(e=>{e.__updateAccessibleName?.();let i=Ue(e);i&&i.setAttribute("aria-sort",{asc:"ascending",desc:"descending"}[String(e.direction)]||"none")})}};var Va=r=>r.offsetParent&&!r.part.contains("body-cell")&&ji(r)&&getComputedStyle(r).visibility!=="hidden",ja=(r,t)=>{let e=r.composedPath();return e.slice(0,e.indexOf(t)).some(i=>i.popover)},mo=r=>class extends r{static get properties(){return{activeItem:{type:Object,notify:!0,value:null,sync:!0}}}ready(){super.ready(),this.$.scroller.addEventListener("click",this._onClick.bind(this)),this.addEventListener("cell-activate",this._activateItem.bind(this)),this.addEventListener("row-activate",this._activateItem.bind(this))}_activateItem(e){let i=e.detail.model,s=i?i.item:null;s&&(this.activeItem=this._itemsEqual(this.activeItem,s)?null:s)}_shouldPreventCellActivationOnClick(e){let{cell:i}=this._getGridEventLocation(e);return e.defaultPrevented||e.skipCellActivate||!i||i.part.contains("details-cell")||i===this.$.emptystatecell||i._content.matches(":focus-within")||this._isFocusable(e.target)||e.target instanceof HTMLLabelElement||ja(e,i)}_onClick(e){if(this._shouldPreventCellActivationOnClick(e))return;let{cell:i}=this._getGridEventLocation(e);i&&this.dispatchEvent(new CustomEvent("cell-activate",{detail:{model:this.__getRowModel(i.parentElement)}}))}_isFocusable(e){return Va(e)}};function Xe(r,t){return r.split(".").reduce((e,i)=>e[i],t)}function go(r,t,e){if(e.length===0)return!1;let i=!0;return r.forEach(({path:s})=>{if(!s||s.indexOf(".")===-1)return;let o=s.replace(/\.[^.]*$/u,"");Xe(o,e[0])===void 0&&(console.warn(`Path "${s}" used for ${t} does not exist in all of the items, ${t} is disabled.`),i=!1)}),i}function Xt(r){return[void 0,null].indexOf(r)>=0?"":isNaN(r)?r.toString():r}function vo(r,t){return r=Xt(r),t=Xt(t),r<t?-1:r>t?1:0}function Ua(r,t){return r.sort((e,i)=>t.map(s=>s.direction==="asc"?vo(Xe(s.path,e),Xe(s.path,i)):s.direction==="desc"?vo(Xe(s.path,i),Xe(s.path,e)):0).reduce((s,o)=>s!==0?s:o,0))}function Wa(r,t){return r.filter(e=>t.every(i=>{let s=Xt(Xe(i.path,e)),o=Xt(i.value).toString().toLowerCase();return s.toString().toLowerCase().includes(o)}))}var bo=r=>(t,e)=>{let i=r?[...r]:[];t.filters&&go(t.filters,"filtering",i)&&(i=Wa(i,t.filters)),Array.isArray(t.sortOrders)&&t.sortOrders.length&&go(t.sortOrders,"sorting",i)&&(i=Ua(i,t.sortOrders));let s=Math.min(i.length,t.pageSize),o=t.page*s,n=o+s,l=i.slice(o,n);e(l,i.length)};var yo=r=>class extends r{static get properties(){return{items:{type:Array,sync:!0}}}static get observers(){return["__dataProviderOrItemsChanged(dataProvider, items, isAttached, items.*)"]}__setArrayDataProvider(e){let i=bo(this.items,{});i.__items=e,this._arrayDataProvider=i,this.size=e.length,this.dataProvider=i}_onDataProviderPageReceived(){super._onDataProviderPageReceived(),this._arrayDataProvider&&(this.size=this._flatSize)}__dataProviderOrItemsChanged(e,i,s){s&&(this._arrayDataProvider?e!==this._arrayDataProvider?(this._arrayDataProvider=void 0,this.items=void 0):i?this._arrayDataProvider.__items===i?this.clearCache():this.__setArrayDataProvider(i):(this._arrayDataProvider=void 0,this.dataProvider=void 0,this.size=0,this.clearCache()):i&&this.__setArrayDataProvider(i))}};var wr=class extends U{#e;#t;update(t,[e,i]){return this.#t||(this.#e=e,this.#t=t.element,this.#t._column=i,this.register(i,this.#t)),p}disconnected(){let t=this.#t._column;this.#e._columnTree.at(-1).includes(t)||this.unregister(t,this.#t)}register(t,e){t._cells=[...t._cells??[],e]}unregister(t,e){t._cells=t._cells.filter(i=>i!==e)}},xo=w(wr);var Cr=class extends M{#e;update(t){return this.#e||(this.#e=t.element,this.#t()),p}#t(){this.#e.childNodes.forEach(t=>{t.nodeType===Node.TEXT_NODE&&(t.nodeValue="")})}},wo=w(Cr);var Sr=class extends U{#e;#t;update(t,[e]){return this.#t||(this.#e=e,this.#t=t.element,this.#e._detailsCellResizeObserver.observe(this.#t),this.#e._frozenCellsChanged()),p}disconnected(){this.#e._detailsCellResizeObserver.unobserve(this.#t),this.#e._frozenCellsChanged()}},Co=w(Sr);var Er=class extends U{#e;update(t,[e]){return this.#e||(this.#e=t.element,this.#e._column=e,e._cells=[...e._cells??[],this.#e],e._sizerCell=this.#e),p}disconnected(){let t=this.#e._column;t._cells=t._cells.filter(e=>e!==this.#e),t._sizerCell=null}},So=w(Er);var Eo=r=>class extends r{__createBodyRow(){let e=document.createDocumentFragment();W(this.#t(),e,{host:this});let i=e.firstElementChild;return i.__id=le(),i.__renderRoot=e,i}__scheduleRenderBody(){this.__renderBodyDebouncer=g.debounce(this.__renderBodyDebouncer,$,()=>{this.__renderBody()})}__renderBody(){this.__renderBodyDebouncer?.cancel(),[...this.$.items.children].forEach(e=>{this.__renderBodyRow(e)})}__renderBodyRow(e){let i=this.#e(e);W(this.#t(i),e.__renderRoot,{host:this});let s=[...e.children];s.forEach(o=>{o.__parentRow=e}),e.__cells=s.filter(o=>o.classList.contains("body-cell"))}__scheduleRenderSizer(){this.__renderSizerDebouncer=g.debounce(this.__renderSizerDebouncer,$,()=>{this.__renderSizer()})}__renderSizer(){this.__renderSizerDebouncer?.cancel(),W(this.#i(),this.$.sizer,{host:this})}#e(e){let i=this._columnTree.at(-1).toSorted((c,h)=>c._order-h._order),s=i.filter(c=>!c.hidden),{index:o}=e,n=this.__getRowModel(e),l=!!n.expanded,a=!!this.__isRowExpandable(e),d=n.level>0||l||a;return{rowId:e.__id,item:this.__getRowItem(e),model:n,ariaRowIndex:o===void 0?void 0:o+this.__a11yGetHeaderRowCount(this._columnTree)+1,ariaLevel:d?n.level+1:void 0,isFirstRow:o===0,isLastRow:o===this._flatSize-1,isOddRow:o%2===1,isEvenRow:o%2===0,isExpanded:l,isCollapsed:a,isSelected:!!n.selected,isNonselectable:this.__isItemSelectable(n.item)===!1,isDetailsOpened:!!n.detailsOpened,cells:i.map(c=>({column:c,isFirstCell:c===s.at(0),isLastCell:c===s.at(-1)}))}}#t=({rowId:e,item:i,model:s,ariaRowIndex:o,ariaLevel:n,isFirstRow:l,isLastRow:a,isOddRow:d,isEvenRow:c,isExpanded:h,isCollapsed:u,isSelected:f,isNonselectable:_,isDetailsOpened:b,cells:N}={})=>{let R={"first-row":l,"last-row":a,"odd-row":d,"even-row":c,"expanded-row":h,"collapsed-row":u,"selected-row":f,"nonselectable-row":_,"details-opened-row":b};return m`
        <tr
          role="row"
          tabindex="-1"
          part="row body-row${se(R)}"
          class="row body-row${V(R)}"
          aria-rowindex="${k(o)}"
          aria-level="${k(n)}"
          ?first="${l}"
          ?last="${a}"
          ?odd="${d}"
          ?even="${c}"
          ?expanded="${h}"
          ?collapsed="${u}"
          ?selected="${f}"
          ?nonselectable="${_}"
          ?details-opened="${b}"
          ?loading="${!i}"
          ${wo()}
        >
          ${Ge(N??[],({column:x})=>x._id,({column:x,isFirstCell:H,isLastCell:fi})=>{if(x.hidden||x._bodyContentHidden)return he(p);let ue={"first-column-cell":H,"last-column-cell":fi,"first-row-cell":l,"last-row-cell":a,"odd-row-cell":d,"even-row-cell":c,"expanded-row-cell":h,"collapsed-row-cell":u,"selected-row-cell":f,"nonselectable-row-cell":_,"details-opened-row-cell":b,"loading-row-cell":!i},Sn=i?Ke(this.cellPartNameGenerator?.(x,s)):{};return he(m`
                <td
                  role="${x.rowHeader?"rowheader":"gridcell"}"
                  part="cell body-cell${se({...ue,...Sn})}"
                  class="cell body-cell${V(ue)}"
                  ?first-column="${H}"
                  ?last-column="${fi}"
                  tabindex="${x._focusButtonMode?p:"-1"}"
                  aria-controls="${this.rowDetailsRenderer?`vaadin-grid-details-cell-${e}`:p}"
                  @keydown="${this.__onCellKeyDown}"
                  @mousedown="${this.__onCellMouseDown}"
                  @mouseenter="${this.__onCellMouseEnter}"
                  @mouseleave="${this.__onCellMouseLeave}"
                  ${xo(this,x)}
                >
                  ${Se(this,`vaadin-grid-body-cell-content-${e}-${x._id}`,{textAlign:x.textAlign,focusButton:x._focusButtonMode})}
                </td>
              `)})}
          ${this.rowDetailsRenderer?m`
                  <td
                    id="vaadin-grid-details-cell-${e}"
                    role="gridcell"
                    part="cell details-cell${se(i?Ke(this.cellPartNameGenerator?.(void 0,s)):{})}"
                    class="cell details-cell"
                    tabindex="-1"
                    frozen
                    ?hidden="${!b}"
                    ._renderer="${b?this.rowDetailsRenderer:A}"
                    @keydown="${this.__onCellKeyDown}"
                    @mousedown="${this.__onCellMouseDown}"
                    @mouseenter="${this.__onCellMouseEnter}"
                    @mouseleave="${this.__onCellMouseLeave}"
                    ${Co(this)}
                  >
                    ${Se(this,`vaadin-grid-details-cell-content-${e}`)}
                  </td>
                `:p}
        </tr>
      `};#i=()=>Ge(this._getColumnsInOrder(),e=>e._id,e=>m`
          <td part="cell body-cell" class="cell body-cell" ${So(e)}>
            ${Se(this,`vaadin-grid-sizer-cell-content-${e._id}`)}
          </td>
        `)};var To=r=>class extends r{static get properties(){return{__pendingRecalculateColumnWidths:{type:Boolean,value:!0}}}static get observers(){return["__dataProviderChangedAutoWidth(dataProvider)","__columnTreeChangedAutoWidth(_columnTree)","__flatSizeChangedAutoWidth(_flatSize)"]}updated(t){super.updated(t),t.has("__hostVisible")&&!t.get("__hostVisible")&&this.__tryToRecalculateColumnWidthsIfPending()}__dataProviderChangedAutoWidth(t){this.__hasHadRenderedRowsForColumnWidthCalculation||this.recalculateColumnWidths()}__columnTreeChangedAutoWidth(t){queueMicrotask(()=>this.recalculateColumnWidths())}__flatSizeChangedAutoWidth(t){requestAnimationFrame(()=>{t&&!this.__hasHadRenderedRowsForColumnWidthCalculation?this.recalculateColumnWidths():this.__tryToRecalculateColumnWidthsIfPending()})}_onDataProviderPageLoaded(){super._onDataProviderPageLoaded(),this.__tryToRecalculateColumnWidthsIfPending()}_updateFrozenColumn(){super._updateFrozenColumn(),this.__tryToRecalculateColumnWidthsIfPending()}__getIntrinsicWidth(t){return this.__intrinsicWidthCache.has(t)||this.__calculateAndCacheIntrinsicWidths([t]),this.__intrinsicWidthCache.get(t)}__getDistributedWidth(t,e){if(t==null||t===this)return 0;let i=Math.max(this.__getIntrinsicWidth(t),this.__getDistributedWidth(this.__getParentColumnGroup(t),t));if(!e)return i;let s=t,o=i,n=s._visibleChildColumns.map(c=>this.__getIntrinsicWidth(c)).reduce((c,h)=>c+h,0),l=Math.max(0,o-n),d=this.__getIntrinsicWidth(e)/n*l;return this.__getIntrinsicWidth(e)+d}_recalculateColumnWidths(){this.__virtualizer.flush(),this.__renderHeaderFooterDebouncer?.flush(),this.__hasHadRenderedRowsForColumnWidthCalculation||=this._getRenderedRows().length>0,this.__intrinsicWidthCache=new Map;let t=this._firstVisibleIndex,e=this._lastVisibleIndex;this.__viewportRowsCache=this._getRenderedRows().filter(o=>o.index>=t&&o.index<=e);let i=this.__getAutoWidthColumns(),s=new Set;for(let o of i){let n=this.__getParentColumnGroup(o);for(;n&&!s.has(n);)s.add(n),n=this.__getParentColumnGroup(n)}this.__calculateAndCacheIntrinsicWidths([...i,...s]),i.forEach(o=>{o.width=`${this.__getDistributedWidth(o)}px`}),this.__intrinsicWidthCache.clear()}__getParentColumnGroup(t){let e=(t.assignedSlot||t).parentElement;return e&&e!==this?e:null}__setVisibleCellContentAutoWidth(t,e){t._allCells.filter(i=>this.$.items.contains(i)?this.__viewportRowsCache.includes(i.parentElement):!0).forEach(i=>{i.__measuringAutoWidth=e,i.__measuringAutoWidth?(i.__originalWidth=i.style.width,i.style.width="auto",i.style.position="absolute"):(i.style.width=i.__originalWidth,delete i.__originalWidth,i.style.position="")}),this.$.scroller.toggleAttribute("measuring-auto-width",e)}__getAutoWidthCellsMaxWidth(t){return t._allCells.reduce((e,i)=>i.__measuringAutoWidth?Math.max(e,i.offsetWidth+1):e,0)}__calculateAndCacheIntrinsicWidths(t){t.forEach(e=>this.__setVisibleCellContentAutoWidth(e,!0)),t.forEach(e=>{let i=this.__getAutoWidthCellsMaxWidth(e);this.__intrinsicWidthCache.set(e,i)}),t.forEach(e=>this.__setVisibleCellContentAutoWidth(e,!1))}recalculateColumnWidths(){if(!this.__isReadyForColumnWidthCalculation()){this.__pendingRecalculateColumnWidths=!0;return}this._recalculateColumnWidths()}__tryToRecalculateColumnWidthsIfPending(){this.__pendingRecalculateColumnWidths&&(this.__pendingRecalculateColumnWidths=!1,this.recalculateColumnWidths())}__getAutoWidthColumns(){return this._getColumns().filter(t=>!t.hidden&&t.autoWidth)}__isReadyForColumnWidthCalculation(){if(!this._columnTree)return!1;let t=this.__getAutoWidthColumns().filter(n=>!customElements.get(n.localName));if(t.length)return Promise.all(t.map(n=>customElements.whenDefined(n.localName))).then(()=>{this.__tryToRecalculateColumnWidthsIfPending()}),!1;let e=[...this.$.items.children].some(n=>n.index===void 0),i=this._debouncerHiddenChanged?.isActive(),s=this.__debounceUpdateFrozenColumn?.isActive(),o=this.clientHeight>0;return!this._dataProviderController.isLoading()&&!e&&!Ts(this)&&!i&&!s&&o}};var Ao=r=>class extends r{static get properties(){return{columnReorderingAllowed:{type:Boolean,value:!1},_orderBaseScope:{type:Number,value:1e7}}}static get observers(){return["_updateOrders(_columnTree)"]}ready(){super.ready(),Ce(this,"track",this._onTrackEvent),this._reorderGhost=this.shadowRoot.querySelector(".reorder-ghost"),this.addEventListener("touchstart",this._onTouchStart.bind(this)),this.addEventListener("touchmove",this._onTouchMove.bind(this)),this.addEventListener("touchend",this._onTouchEnd.bind(this)),this.addEventListener("contextmenu",this._onContextMenu.bind(this))}_onContextMenu(e){this.hasAttribute("reordering")&&(e.preventDefault(),Ae||this._onTrackEnd())}_cancelReorderForMultiTouch(e){return e.touches.length>1?(clearTimeout(this._startTouchReorderTimeout),this._draggedColumn&&this._onTrackEnd(),!0):!1}_onTouchStart(e){this._cancelReorderForMultiTouch(e)||(this._startTouchReorderTimeout=setTimeout(()=>{this._onTrackStart({detail:{x:e.touches[0].clientX,y:e.touches[0].clientY}})},100))}_onTouchMove(e){this._cancelReorderForMultiTouch(e)||(this._draggedColumn&&e.preventDefault(),clearTimeout(this._startTouchReorderTimeout))}_onTouchEnd(){clearTimeout(this._startTouchReorderTimeout),this._onTrackEnd()}_onTrackEvent(e){if(e.detail.state==="start"){let i=e.composedPath(),s=i[i.indexOf(this.$.header)-2];if(!s||!s._content||s._content.matches(":focus-within")||this.$.scroller.hasAttribute("column-resizing"))return;this._touchDevice||this._onTrackStart(e)}else e.detail.state==="track"?this._onTrack(e):e.detail.state==="end"&&this._onTrackEnd(e)}_onTrackStart(e){if(!this.columnReorderingAllowed)return;let i=e.composedPath?.();if(i?.slice(0,Math.max(0,i.indexOf(this))).some(o=>o.draggable))return;let s=this._cellFromPoint(e.detail.x,e.detail.y);if(!(!s||!s.part.contains("header-cell"))){for(this.toggleAttribute("reordering",!0),this._draggedColumn=s._column;this._draggedColumn.parentElement.childElementCount===1;)this._draggedColumn=this._draggedColumn.parentElement;this._setSiblingsReorderStatus(this._draggedColumn,"allowed"),this._draggedColumn._reorderStatus="dragging",this._updateGhost(s),this._reorderGhost.style.visibility="visible",this._updateGhostPosition(e.detail.x,this._touchDevice?e.detail.y-50:e.detail.y),this._autoScroller()}}_onTrack(e){if(!this._draggedColumn)return;let i=this._cellFromPoint(e.detail.x,e.detail.y);if(!i)return;let s=this._getTargetColumn(i,this._draggedColumn);if(this._isSwapAllowed(this._draggedColumn,s)&&this._isSwappableByPosition(s,e.detail.x)){let o=this._columnTree.findIndex(c=>c.includes(s)),n=this._getColumnsInOrder(o),l=n.indexOf(this._draggedColumn),a=n.indexOf(s),d=l<a?1:-1;for(let c=l;c!==a;c+=d)this._swapColumnOrders(this._draggedColumn,n[c+d]);this.__renderBody(),this.__renderSizer(),this.__renderHeaderFooter()}this._updateGhostPosition(e.detail.x,this._touchDevice?e.detail.y-50:e.detail.y),this._lastDragClientX=e.detail.x}_onTrackEnd(){this._draggedColumn&&(this.toggleAttribute("reordering",!1),this._draggedColumn._reorderStatus="",this._setSiblingsReorderStatus(this._draggedColumn,""),this._draggedColumn=null,this._lastDragClientX=null,this._reorderGhost.style.visibility="hidden",this.dispatchEvent(new CustomEvent("column-reorder",{detail:{columns:this._getColumnsInOrder()}})))}_getColumnsInOrder(e=this._columnTree.length-1){return this._columnTree[e].filter(i=>!i.hidden).sort((i,s)=>i._order-s._order)}_cellFromPoint(e=0,i=0){this._draggedColumn||this.$.scroller.toggleAttribute("no-content-pointer-events",!0);let s=this.shadowRoot.elementFromPoint(e,i);return this.$.scroller.toggleAttribute("no-content-pointer-events",!1),this._getCellFromElement(s)}_getCellFromElement(e){if(e){if(e._column)return e;let{parentElement:i}=e;if(i?._focusButton===e)return i}return null}_updateGhostPosition(e,i){let s=this._reorderGhost.getBoundingClientRect(),o=e-s.width/2,n=i-s.height/2,l=parseInt(this._reorderGhost._left||0),a=parseInt(this._reorderGhost._top||0);this._reorderGhost._left=l-(s.left-o),this._reorderGhost._top=a-(s.top-n),this._reorderGhost.style.transform=`translate(${this._reorderGhost._left}px, ${this._reorderGhost._top}px)`}_updateGhost(e){let i=this._reorderGhost;i.textContent=e._content.innerText;let s=window.getComputedStyle(e);return["boxSizing","display","width","height","background","alignItems","padding","border","flex-direction","overflow"].forEach(o=>{i.style[o]=s[o]}),i}_updateOrders(e){e!==void 0&&(e[0].forEach(i=>{i._order=0}),Ks(e[0],this._orderBaseScope,0))}_resetColumnOrder(){this._columnTree===void 0||this._columnTree.every(i=>i.every((s,o)=>o===0||s._order>=i[o-1]._order))||(this._columnTree=this._getColumnTree())}_setSiblingsReorderStatus(e,i){X(e.parentNode,s=>{/column/u.test(s.localName)&&this._isSwapAllowed(s,e)&&(s._reorderStatus=i)})}_autoScroller(){if(this._lastDragClientX){let e=this._lastDragClientX-this.getBoundingClientRect().right+50,i=this.getBoundingClientRect().left-this._lastDragClientX+50;e>0?this.$.table.scrollLeft+=e/10:i>0&&(this.$.table.scrollLeft-=i/10)}this._draggedColumn&&setTimeout(()=>this._autoScroller(),10)}_isSwapAllowed(e,i){if(e&&i){let s=e!==i,o=e.parentElement===i.parentElement,n=e.frozen&&i.frozen||e.frozenToEnd&&i.frozenToEnd||!e.frozen&&!e.frozenToEnd&&!i.frozen&&!i.frozenToEnd;return s&&o&&n}}_isSwappableByPosition(e,i){let s=Array.from(this.$.header.querySelectorAll("tr:not([hidden]) .header-cell")).find(l=>e.contains(l._column)),o=this.$.header.querySelector("tr:not([hidden]) [reorder-status=dragging]").getBoundingClientRect(),n=s.getBoundingClientRect();return n.left>o.left?i>n.right-o.width:i<n.left+o.width}_swapColumnOrders(e,i){[e._order,i._order]=[i._order,e._order],this.__scheduleRenderBody(),this.__scheduleRenderSizer(),this.__scheduleRenderHeaderFooter(),this._debounceUpdateFrozenColumn()}_getTargetColumn(e,i){if(e&&i){let s=e._column;for(;s.parentElement!==i.parentElement&&s!==this;)s=s.parentElement;return s.parentElement===i.parentElement?s:e._column}}};var Io=r=>class extends r{ready(){super.ready();let e=this.$.scroller;Ce(e,"track",this._onHeaderTrack.bind(this)),e.addEventListener("touchstart",i=>{i.touches.length>1&&e.removeAttribute("column-resizing")}),e.addEventListener("touchmove",i=>{if(i.touches.length>1){e.removeAttribute("column-resizing");return}e.hasAttribute("column-resizing")&&i.preventDefault()}),e.addEventListener("contextmenu",i=>i.target.part.contains("resize-handle")&&i.preventDefault()),e.addEventListener("mousedown",i=>i.target.part.contains("resize-handle")&&i.preventDefault())}_onHeaderTrack(e){let i=e.target;if(i.part.contains("resize-handle")){if(e.detail.state!=="start"&&!this.$.scroller.hasAttribute("column-resizing"))return;let o=i.parentElement._column;for(this.$.scroller.toggleAttribute("column-resizing",!0);o.localName==="vaadin-grid-column-group";)o=o._childColumns.slice(0).sort((h,u)=>h._order-u._order).filter(h=>!h.hidden).pop();let n=this.__isRTL,l=e.detail.x,a=o._headerCell,d=[...a.parentElement.children];if(a.offsetWidth){let h=getComputedStyle(a._content),u=10+parseInt(h.paddingLeft)+parseInt(h.paddingRight)+parseInt(h.borderLeftWidth)+parseInt(h.borderRightWidth)+parseInt(h.marginLeft)+parseInt(h.marginRight),f,_=a.offsetWidth,b=a.getBoundingClientRect();a.hasAttribute("frozen-to-end")?f=_+(n?l-b.right:b.left-l):f=_+(n?b.left-l:l-b.right),o.width=`${Math.max(u,f)}px`,o.flexGrow=0}d.slice(0,d.indexOf(a)).forEach(h=>{h._column.width=`${h.offsetWidth}px`,h._column.flexGrow=0}),this.__renderHeaderFooterDebouncer?.flush();let c=this._frozenToEndCells[0];if(c&&this.$.table.scrollWidth>this.$.table.offsetWidth){let h=c.getBoundingClientRect(),u=l-(n?h.right:h.left);(n&&u<=0||!n&&u>=0)&&(this.$.table.scrollLeft+=u)}e.detail.state==="end"&&(this.$.scroller.toggleAttribute("column-resizing",!1),this.dispatchEvent(new CustomEvent("column-resize",{detail:{resizedColumn:o}}))),this.__updateHorizontalScrollPosition()}}};var Yt=class r{context;items=[];pendingRequests={};#e={};#t;#i=0;#r=0;constructor(t,e,i,s,o){this.context=t,this.pageSize=e,this.size=i,this.parentCache=s,this.parentCacheIndex=o,this.#r=i||0}get parentItem(){return this.parentCache&&this.parentCache.items[this.parentCacheIndex]}get subCaches(){return Object.values(this.#e)}get isLoading(){return Object.keys(this.pendingRequests).length>0?!0:this.subCaches.some(t=>t.isLoading)}get flatSize(){return this.#r}get pageSize(){return this.#t}set pageSize(t){this.#t=t,this.pendingRequests={},this.subCaches.forEach(e=>{e.pageSize=t})}get size(){return this.#i}set size(t){if(this.#i!==t){if(this.#i=t,this.context.placeholder!==void 0){this.items.length=t||0;for(let i=0;i<t;i++)this.items[i]||=this.context.placeholder}this.items.length>t&&(this.items.length=t||0),Object.keys(this.pendingRequests).forEach(i=>{parseInt(i)*this.pageSize>=this.size&&delete this.pendingRequests[i]})}}recalculateFlatSize(){this.#r=!this.parentItem||this.context.isExpanded(this.parentItem)?this.size+this.subCaches.reduce((t,e)=>(e.recalculateFlatSize(),t+e.flatSize),0):0}setPage(t,e){let i=t*this.pageSize;e.forEach((s,o)=>{let n=i+o;(this.size===void 0||n<this.size)&&(this.items[n]=s)})}getSubCache(t){return this.#e[t]}removeSubCache(t){delete this.#e[t]}removeSubCaches(){this.#e={}}createSubCache(t){let e=new r(this.context,this.pageSize,0,this,t);return this.#e[t]=e,e}getFlatIndex(t){let e=Math.max(0,Math.min(this.size-1,t));return this.subCaches.reduce((i,s)=>{let o=s.parentCacheIndex;return e>o?i+s.flatSize:i},e)}};function Tr(r,t,e=0){let i=t;for(let s of r.subCaches){let o=s.parentCacheIndex;if(i<=o)break;if(i<=o+s.flatSize)return Tr(s,i-o-1,e+1);i-=s.flatSize}return{cache:r,item:r.items[i],index:i,page:Math.floor(i/r.pageSize),level:e}}function Ar({getItemId:r},t,e,i=0,s=0){for(let o=0;o<t.items.length;o++){let n=t.items[o];if(n&&r(n)===r(e))return{cache:t,level:i,item:n,index:o,page:Math.floor(o/t.pageSize),subCache:t.getSubCache(o),flatIndex:s+t.getFlatIndex(o)}}for(let o of t.subCaches){let n=s+t.getFlatIndex(o.parentCacheIndex),l=Ar({getItemId:r},o,e,i+1,n+1);if(l)return l}}function Ir(r,[t,...e],i=0){t===1/0&&(t=r.size-1);let s=r.getFlatIndex(t),o=r.getSubCache(t);return o?.flatSize>0&&e.length?Ir(o,e,i+s+1):i+s}var Zt=class extends EventTarget{host;dataProvider;dataProviderParams;isExpanded;getItemId;rootCache;placeholder;isPlaceholder;constructor(t,{size:e,pageSize:i,isExpanded:s,getItemId:o,isPlaceholder:n,placeholder:l,dataProvider:a,dataProviderParams:d}){super(),this.host=t,this.getItemId=o,this.isExpanded=s,this.placeholder=l,this.isPlaceholder=n,this.dataProvider=a,this.dataProviderParams=d,this.rootCache=this.#t(i,e)}get flatSize(){return this.rootCache.flatSize}get pageSize(){return this.rootCache.pageSize}get#e(){return{isExpanded:this.isExpanded,placeholder:this.placeholder}}isLoading(){return this.rootCache.isLoading}setPageSize(t){this.rootCache.pageSize=t}setDataProvider(t){this.dataProvider=t}recalculateFlatSize(){this.rootCache.recalculateFlatSize()}clearCache(){this.rootCache=this.#t(this.rootCache.pageSize,this.rootCache.size)}getFlatIndexContext(t){return Tr(this.rootCache,t)}getItemContext(t){return Ar({getItemId:this.getItemId},this.rootCache,t)}getFlatIndexByPath(t){return Ir(this.rootCache,t)}ensureFlatIndexLoaded(t){let{cache:e,page:i,item:s}=this.getFlatIndexContext(t);this.#r(s)||this.#i(e,i)}ensureFlatIndexHierarchy(t){let{cache:e,item:i,index:s}=this.getFlatIndexContext(t);if(this.#r(i)&&this.isExpanded(i)&&!e.getSubCache(s)){let o=e.createSubCache(s);this.#i(o,0)}}loadFirstPage(){this.#i(this.rootCache,0)}_shouldLoadCachePage(t,e){return!0}#t(t,e){return new Yt(this.#e,t,e)}#i(t,e){if(!this.dataProvider||t.pendingRequests[e]||!this._shouldLoadCachePage(t,e))return;let i={page:e,pageSize:t.pageSize,parentItem:t.parentItem};this.dataProviderParams&&(i={...i,...this.dataProviderParams()});let s=(o,n)=>{t.pendingRequests[e]===s&&(n!==void 0?t.size=n:i.parentItem&&(t.size=o.length),t.setPage(e,o),this.recalculateFlatSize(),this.dispatchEvent(new CustomEvent("page-received")),delete t.pendingRequests[e],this.dispatchEvent(new CustomEvent("page-loaded")))};t.pendingRequests[e]=s,this.dispatchEvent(new CustomEvent("page-requested")),this.dataProvider(i,s)}#r(t){return this.isPlaceholder?!this.isPlaceholder(t):this.placeholder?t!==this.placeholder:!!t}};var ko=r=>class extends r{static get properties(){return{size:{type:Number,notify:!0,sync:!0},_flatSize:{type:Number,sync:!0},pageSize:{type:Number,value:50,observer:"_pageSizeChanged",sync:!0},dataProvider:{type:Object,notify:!0,observer:"_dataProviderChanged",sync:!0},loading:{type:Boolean,notify:!0,readOnly:!0,reflectToAttribute:!0},_hasData:{type:Boolean,value:!1,sync:!0},itemHasChildrenPath:{type:String,value:"children",observer:"__itemHasChildrenPathChanged",sync:!0},itemIdPath:{type:String,value:null,sync:!0},expandedItems:{type:Object,notify:!0,value:()=>[],sync:!0},__expandedKeys:{type:Object,computed:"__computeExpandedKeys(itemIdPath, expandedItems)"}}}static get observers(){return["_sizeChanged(size)","_expandedItemsChanged(expandedItems)"]}constructor(){super(),this._dataProviderController=new Zt(this,{size:this.size||0,pageSize:this.pageSize,getItemId:this.getItemId.bind(this),isExpanded:this._isExpanded.bind(this),dataProvider:this.dataProvider?this.dataProvider.bind(this):null,dataProviderParams:()=>({sortOrders:this._mapSorters(),filters:this._mapFilters()})}),this._dataProviderController.addEventListener("page-requested",this._onDataProviderPageRequested.bind(this)),this._dataProviderController.addEventListener("page-received",this._onDataProviderPageReceived.bind(this)),this._dataProviderController.addEventListener("page-loaded",this._onDataProviderPageLoaded.bind(this))}_sizeChanged(e){this._dataProviderController.rootCache.size=e,this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize}__itemHasChildrenPathChanged(e,i){!i&&e==="children"||this.requestContentUpdate()}__getRowLevel(e){let{level:i}=this._dataProviderController.getFlatIndexContext(e.index);return i}__getRowItem(e){let{item:i}=this._dataProviderController.getFlatIndexContext(e.index);return i}__ensureRowItem(e){this._dataProviderController.ensureFlatIndexLoaded(e.index)}__ensureRowHierarchy(e){this._dataProviderController.ensureFlatIndexHierarchy(e.index)}getItemId(e){return this.itemIdPath?ye(this.itemIdPath,e):e}_isExpanded(e){return this.__expandedKeys?.has(this.getItemId(e))}_hasChildren(e){return this.itemHasChildrenPath&&e&&!!ye(this.itemHasChildrenPath,e)}_expandedItemsChanged(){this._dataProviderController.recalculateFlatSize(),this._flatSize=this._dataProviderController.flatSize,this.__updateVisibleRows()}__computeExpandedKeys(e,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}expandItem(e){this._isExpanded(e)||(this.expandedItems=[...this.expandedItems,e])}collapseItem(e){this._isExpanded(e)&&(this.expandedItems=this.expandedItems.filter(i=>!this._itemsEqual(i,e)))}_onDataProviderPageRequested(){this._setLoading(!0)}_onDataProviderPageReceived(){this._flatSize!==this._dataProviderController.flatSize&&(this._shouldLoadAllRenderedRowsAfterPageLoad=!0,this._flatSize=this._dataProviderController.flatSize),this._getRenderedRows().forEach(e=>this.__ensureRowHierarchy(e)),this._hasData=!0}_onDataProviderPageLoaded(){this._debouncerApplyCachedData=g.debounce(this._debouncerApplyCachedData,L.after(0),()=>{this._setLoading(!1);let e=this._shouldLoadAllRenderedRowsAfterPageLoad;this._shouldLoadAllRenderedRowsAfterPageLoad=!1,this._getRenderedRows().forEach(i=>{this.__updateRow(i),e&&this.__ensureRowItem(i)}),this.__scrollToPendingIndexes(),this.__dispatchPendingBodyCellFocus()}),this._dataProviderController.isLoading()||this._debouncerApplyCachedData.flush()}__debounceClearCache(){this.__clearCacheDebouncer=g.debounce(this.__clearCacheDebouncer,$,()=>this.clearCache())}clearCache(){this._dataProviderController.clearCache(),this._dataProviderController.rootCache.size=this.size||0,this._dataProviderController.recalculateFlatSize(),this._hasData=!1,this.__updateVisibleRows(),(!this.__virtualizer||!this.__virtualizer.size)&&this._dataProviderController.loadFirstPage()}_pageSizeChanged(e,i){this._dataProviderController.setPageSize(e),i!==void 0&&e!==i&&this.clearCache()}_checkSize(){this.size===void 0&&this._flatSize===0&&console.warn("The <vaadin-grid> needs the total number of items in order to display rows, which you can specify either by setting the `size` property, or by providing it to the second argument of the `dataProvider` function `callback` call.")}_dataProviderChanged(e,i){this._dataProviderController.setDataProvider(e?e.bind(this):null),i!==void 0&&this.clearCache(),this._ensureFirstPageLoaded(),this._debouncerCheckSize=g.debounce(this._debouncerCheckSize,L.after(2e3),this._checkSize.bind(this))}_ensureFirstPageLoaded(){this._hasData||this._dataProviderController.loadFirstPage()}_itemsEqual(e,i){return this.getItemId(e)===this.getItemId(i)}};var ht={BETWEEN:"between",ON_TOP:"on-top",ON_TOP_OR_BETWEEN:"on-top-or-between",ON_GRID:"on-grid"},ce={ON_TOP:"on-top",ABOVE:"above",BELOW:"below",EMPTY:"empty"},$o=r=>class extends r{static get properties(){return{dropMode:{type:String,sync:!0},rowsDraggable:{type:Boolean,sync:!0},dragFilter:{type:Function,sync:!0},dropFilter:{type:Function,sync:!0},__dndAutoScrollThreshold:{value:50},__draggedItems:{value:()=>[]}}}static get observers(){return["_dragDropAccessChanged(rowsDraggable, dropMode, dragFilter, dropFilter, loading)"]}constructor(){super(),this.__onDocumentDragStart=this.__onDocumentDragStart.bind(this)}ready(){super.ready(),this.$.table.addEventListener("dragstart",this._onDragStart.bind(this)),this.$.table.addEventListener("dragend",this._onDragEnd.bind(this)),this.$.table.addEventListener("dragover",this._onDragOver.bind(this)),this.$.table.addEventListener("dragleave",this._onDragLeave.bind(this)),this.$.table.addEventListener("drop",this._onDrop.bind(this)),this.$.table.addEventListener("dragenter",e=>{this.dropMode&&(e.preventDefault(),e.stopPropagation())})}connectedCallback(){super.connectedCallback(),document.addEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}disconnectedCallback(){super.disconnectedCallback(),document.removeEventListener("dragstart",this.__onDocumentDragStart,{capture:!0})}_onDragStart(e){if(this.rowsDraggable){let i=e.target;if(i.localName==="vaadin-grid-cell-content"&&(i=Ue(i)?.__parentRow),!i||i.parentNode!==this.$.items)return;if(e.stopPropagation(),this.toggleAttribute("dragging-rows",!0),this._safari){let l=i.style.transform;i.style.top=/translateY\((.*)\)/u.exec(l)[1],i.style.transform="none",requestAnimationFrame(()=>{i.style.top="",i.style.transform=l})}let s=i.getBoundingClientRect();e.dataTransfer.setDragImage(i,e.clientX-s.left,e.clientY-s.top);let o=[i];this._isSelected(i._item)&&(o=this.__getViewportRows().filter(l=>this._isSelected(l._item)).filter(l=>!this.dragFilter||this.dragFilter(this.__getRowModel(l)))),this.__draggedItems=o.map(l=>l._item),e.dataTransfer.setData("text",this.__formatDefaultTransferData(o)),st(i,{dragstart:o.length>1?`${o.length}`:""}),this.style.setProperty("--_grid-drag-start-x",`${e.clientX-s.left+20}px`),this.style.setProperty("--_grid-drag-start-y",`${e.clientY-s.top+10}px`),requestAnimationFrame(()=>{st(i,{dragstart:!1}),this.style.setProperty("--_grid-drag-start-x",""),this.style.setProperty("--_grid-drag-start-y",""),this.requestContentUpdate()});let n=new CustomEvent("grid-dragstart",{detail:{draggedItems:[...this.__draggedItems],setDragData:(l,a)=>e.dataTransfer.setData(l,a),setDraggedItemsCount:l=>i.setAttribute("dragstart",l)}});n.originalEvent=e,this.dispatchEvent(n)}}_onDragEnd(e){this.toggleAttribute("dragging-rows",!1),e.stopPropagation();let i=new CustomEvent("grid-dragend");i.originalEvent=e,this.dispatchEvent(i),this.__draggedItems=[],this.requestContentUpdate()}_onDragLeave(e){this.dropMode&&(e.stopPropagation(),this._clearDragStyles())}_onDragOver(e){if(this.dropMode){if(this._dropLocation=void 0,this._dragOverItem=void 0,this.__dndAutoScroll(e.clientY)){this._clearDragStyles();return}let i=e.composedPath().find(s=>s.localName==="tr");if(this.__updateRowScrollPositionProperty(i),!this._flatSize||this.dropMode===ht.ON_GRID)this._dropLocation=ce.EMPTY;else if(!i||i.parentNode!==this.$.items){if(i)return;if(this.dropMode===ht.BETWEEN||this.dropMode===ht.ON_TOP_OR_BETWEEN)i=Array.from(this.$.items.children).filter(s=>!s.hidden).pop(),this._dropLocation=ce.BELOW;else return}else{let s=i.getBoundingClientRect();if(this._dropLocation=ce.ON_TOP,this.dropMode===ht.BETWEEN){let o=e.clientY-s.top<s.bottom-e.clientY;this._dropLocation=o?ce.ABOVE:ce.BELOW}else this.dropMode===ht.ON_TOP_OR_BETWEEN&&(e.clientY-s.top<s.height/3?this._dropLocation=ce.ABOVE:e.clientY-s.top>s.height/3*2&&(this._dropLocation=ce.BELOW))}if(i?.hasAttribute("drop-disabled")){this._dropLocation=void 0;return}e.stopPropagation(),e.preventDefault(),this._dropLocation===ce.EMPTY?this.toggleAttribute("dragover",!0):i?(this._dragOverItem=i._item,i.getAttribute("dragover")!==this._dropLocation&&ur(i,{dragover:this._dropLocation})):this._clearDragStyles()}}__onDocumentDragStart(e){if(e.target.contains(this)){let i=[e.target,this.$.items,this.$.scroller],s=i.map(o=>o.style.cssText);this.$.table.scrollHeight>2e4&&(this.$.scroller.style.display="none"),mi&&(e.target.style.willChange="transform"),oe&&(this.$.items.style.flexShrink=1),requestAnimationFrame(()=>{i.forEach((o,n)=>{o.style.cssText=s[n]})})}}__dndAutoScroll(e){if(this.__dndAutoScrolling)return!0;let i=this.$.header.getBoundingClientRect().bottom,s=this.$.footer.getBoundingClientRect().top,o=i-e+this.__dndAutoScrollThreshold,n=e-s+this.__dndAutoScrollThreshold,l=0;if(n>0?l=n*2:o>0&&(l=-o*2),l){let a=this.$.table.scrollTop;if(this.$.table.scrollTop+=l,a!==this.$.table.scrollTop)return this.__dndAutoScrolling=!0,setTimeout(()=>{this.__dndAutoScrolling=!1},20),!0}}__getViewportRows(){let e=this.$.header.getBoundingClientRect().bottom,i=this.$.footer.getBoundingClientRect().top;return Array.from(this.$.items.children).filter(s=>{let o=s.getBoundingClientRect();return o.bottom>e&&o.top<i})}_clearDragStyles(){this.removeAttribute("dragover"),X(this.$.items,e=>{ur(e,{dragover:null})})}__updateDragSourceParts(e,i){st(e,{"drag-source":this.__draggedItems.includes(i.item)})}_onDrop(e){if(this.dropMode&&this._dropLocation){e.stopPropagation(),e.preventDefault();let i=e.dataTransfer.types&&Array.from(e.dataTransfer.types).map(o=>({type:o,data:e.dataTransfer.getData(o)}));this._clearDragStyles();let s=new CustomEvent("grid-drop",{bubbles:e.bubbles,cancelable:e.cancelable,detail:{dropTargetItem:this._dragOverItem,dropLocation:this._dropLocation,dragData:i}});s.originalEvent=e,this.dispatchEvent(s)}}__formatDefaultTransferData(e){return e.map(i=>We(i).filter(s=>!s.hidden).map(s=>s._content.textContent.trim()).filter(s=>s).join("	")).join(`
`)}_dragDropAccessChanged(){this.filterDragAndDrop()}filterDragAndDrop(){X(this.$.items,e=>{e.hidden||this._filterDragAndDrop(e,this.__getRowModel(e))})}_filterDragAndDrop(e,i){let s=this.loading||e.hasAttribute("loading"),o=!this.rowsDraggable||s||this.dragFilter&&!this.dragFilter(i),n=!this.dropMode||s||this.dropFilter&&!this.dropFilter(i),l=mi?"draggable-source":"draggable";Wt(e,a=>{z(a._content,l,!o)}),st(e,{"drag-disabled":!!o,"drop-disabled":!!n})}};function Mo(r,t){if(!r||!t||r.length!==t.length)return!1;for(let e=0,i=r.length;e<i;e++)if(r[e]instanceof Array&&t[e]instanceof Array){if(!Mo(r[e],t[e]))return!1}else if(r[e]!==t[e])return!1;return!0}var zo=r=>class extends r{static get properties(){return{_columnTree:{type:Object,sync:!0}}}ready(){super.ready(),this._addNodeObserver()}_hasColumnGroups(e){return e.some(i=>i.localName==="vaadin-grid-column-group")}_getChildColumns(e){return je.getColumns(e)}_flattenColumnGroups(e){return e.map(i=>i.localName==="vaadin-grid-column-group"?this._getChildColumns(i):[i]).reduce((i,s)=>i.concat(s),[])}_getColumnTree(){let e=je.getColumns(this),i=[e],s=e;for(;this._hasColumnGroups(s);)s=this._flattenColumnGroups(s),i.push(s);return i}_debounceUpdateColumnTree(){this.__updateColumnTreeDebouncer=g.debounce(this.__updateColumnTreeDebouncer,$,()=>this._updateColumnTree())}_updateColumnTree(){let e=this._getColumnTree();Mo(e,this._columnTree)||(this._columnTree=e)}_addNodeObserver(){this._observer=new je(this,(e,i)=>{let s=i.flatMap(n=>n._allCells),o=n=>s.filter(l=>l?._content.contains(n)).length;this.__removeSorters(this._sorters.filter(o)),this.__removeFilters(this._filters.filter(o)),this._debounceUpdateColumnTree(),this._debouncerCheckImports=g.debounce(this._debouncerCheckImports,L.after(2e3),this._checkImports.bind(this)),this._ensureFirstPageLoaded()})}_checkImports(){["vaadin-grid-column-group","vaadin-grid-filter","vaadin-grid-filter-column","vaadin-grid-tree-toggle","vaadin-grid-selection-column","vaadin-grid-sort-column","vaadin-grid-sorter"].forEach(e=>{this.querySelector(e)&&!customElements.get(e)&&console.warn(`Make sure you have imported the required module for <${e}> element.`)})}_isColumnElement(e){return e.nodeType===Node.ELEMENT_NODE&&/\bcolumn\b/u.test(e.localName)}};var Po=r=>class extends r{getEventContext(e){let i={},{cell:s}=this._getGridEventLocation(e);return s&&(i.section=["body","header","footer","details"].find(o=>s.part.contains(`${o}-cell`)),s._column&&(i.column=s._column),(i.section==="body"||i.section==="details")&&Object.assign(i,this.__getRowModel(s.__parentRow))),i}};var Ro=r=>class extends r{static get properties(){return{_filters:{type:Array,value:()=>[]}}}constructor(){super(),this._filterChanged=this._filterChanged.bind(this),this.addEventListener("filter-changed",this._filterChanged)}_filterChanged(e){e.stopPropagation(),this.__addFilter(e.target),this.__applyFilters()}__removeFilters(e){e.length!==0&&(this._filters=this._filters.filter(i=>e.indexOf(i)<0),this.__applyFilters())}__addFilter(e){this._filters.indexOf(e)===-1&&this._filters.push(e)}__applyFilters(){this.dataProvider&&this.isAttached&&this.clearCache()}_mapFilters(){return this._filters.map(e=>({path:e.path,value:e.value}))}};function Qt(r){return r instanceof HTMLTableRowElement}function ct(r){return r instanceof HTMLTableCellElement}function Ee(r){return r.classList.contains("details-cell")}var Oo=r=>class extends r{static get properties(){return{_headerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_itemsFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_footerFocusable:{type:Object,observer:"_focusableChanged",sync:!0},_navigatingIsHidden:Boolean,_focusedItemIndex:{type:Number,value:0},_focusedColumnOrder:Number,_focusedCell:{type:Object,observer:"_focusedCellChanged",sync:!0},interacting:{type:Boolean,value:!1,reflectToAttribute:!0,readOnly:!0,observer:"_interactingChanged"}}}get __rowFocusMode(){return[this._headerFocusable,this._itemsFocusable,this._footerFocusable].some(Qt)}set __rowFocusMode(e){["_itemsFocusable","_footerFocusable","_headerFocusable"].forEach(i=>{let s=this[i];if(e){let o=s?.parentElement;ct(s)?this[i]=o:ct(o)&&(this[i]=o.parentElement)}else if(!e&&Qt(s)){let o=s.firstElementChild;this[i]=o._focusButton||o}})}get _visibleItemsCount(){return this._lastVisibleIndex-this._firstVisibleIndex-1}ready(){super.ready(),!(this._ios||this._android)&&(this.addEventListener("keydown",this._onKeyDown),this.addEventListener("keyup",this._onKeyUp),this.addEventListener("focusin",this._onFocusIn),this.addEventListener("focusout",this._onFocusOut),this.$.table.addEventListener("focusin",this._onContentFocusIn.bind(this)),this.addEventListener("mousedown",()=>{this.toggleAttribute("navigating",!1),this._isMousedown=!0,this._focusedColumnOrder=void 0}),this.addEventListener("mouseup",()=>{this._isMousedown=!1}))}_focusableChanged(e,i){i?.setAttribute("tabindex","-1"),e&&this._updateGridSectionFocusTarget(e)}_focusedCellChanged(e,i){i&&ie(i,"focused-cell",!1),e&&ie(e,"focused-cell",!0)}_interactingChanged(){this._updateGridSectionFocusTarget(this._headerFocusable),this._updateGridSectionFocusTarget(this._itemsFocusable),this._updateGridSectionFocusTarget(this._footerFocusable)}__updateItemsFocusable(){if(!this._itemsFocusable)return;let e=this.shadowRoot.activeElement===this._itemsFocusable;this._getRenderedRows().forEach(i=>{if(i.index===this._focusedItemIndex)if(this.__rowFocusMode)this._itemsFocusable=i;else{let s=this._itemsFocusable.parentElement,o=this._itemsFocusable;if(s){ct(s)&&(o=s,s=s.parentElement);let n=[...s.children].indexOf(o);this._itemsFocusable=this.__getFocusable(i,i.children[n])}}}),e&&this._itemsFocusable.focus()}_onKeyDown(e){let i=e.key,s;switch(i){case"ArrowUp":case"ArrowDown":case"ArrowLeft":case"ArrowRight":case"PageUp":case"PageDown":case"Home":case"End":s="Navigation";break;case"Enter":case"Escape":case"F2":s="Interaction";break;case"Tab":s="Tab";break;case" ":s="Space";break;default:break}this._detectInteracting(e),this.interacting&&s!=="Interaction"&&(s=void 0),s&&this[`_on${s}KeyDown`](e,i)}__ensureFlatIndexInViewport(e){let i=[...this.$.items.children].find(s=>s.index===e);i?this.__scrollIntoViewport(i):this._scrollToFlatIndex(e)}__isRowExpandable(e){return this._hasChildren(e._item)&&!this._isExpanded(e._item)}__isRowCollapsible(e){return this._isExpanded(e._item)}_onNavigationKeyDown(e,i){e.preventDefault();let s=this.__isRTL,o=e.composedPath().find(Qt),n=e.composedPath().find(ct),l=0,a=0;switch(i){case"ArrowRight":l=s?-1:1;break;case"ArrowLeft":l=s?1:-1;break;case"Home":this.__rowFocusMode||e.ctrlKey?a=-1/0:l=-1/0;break;case"End":this.__rowFocusMode||e.ctrlKey?a=1/0:l=1/0;break;case"ArrowDown":a=1;break;case"ArrowUp":a=-1;break;case"PageDown":if(this.$.items.contains(o)){let h=this.__getIndexInGroup(o,this._focusedItemIndex);this._scrollToFlatIndex(h)}a=this._visibleItemsCount;break;case"PageUp":a=-this._visibleItemsCount;break;default:break}if(this.__rowFocusMode&&!o||!this.__rowFocusMode&&!n)return;let d=s?"ArrowLeft":"ArrowRight",c=s?"ArrowRight":"ArrowLeft";if(i===d){if(this.__rowFocusMode){if(this.__isRowExpandable(o)){this.expandItem(o._item);return}this.__rowFocusMode=!1,this._onCellNavigation(o.firstElementChild,0,0);return}}else if(i===c){if(this.__rowFocusMode){if(this.__isRowCollapsible(o)){this.collapseItem(o._item);return}}else if(n===o.firstElementChild||Ee(n)){this.__rowFocusMode=!0,this._onRowNavigation(o,0);return}}this.__rowFocusMode?this._onRowNavigation(o,a):this._onCellNavigation(n,l,a)}_onRowNavigation(e,i){let{dstRow:s}=this.__navigateRows(i,e);s?.focus()}__getIndexInGroup(e,i){let s=e.parentNode;return s===this.$.items?i??e.index:[...s.children].indexOf(e)}__navigateRows(e,i,s){let o=this.__getIndexInGroup(i,this._focusedItemIndex),n=i.parentNode,l=(n===this.$.items?this._flatSize:n.children.length)-1,a=Math.max(0,Math.min(o+e,l));if(n!==this.$.items){if(a>o)for(;a<l&&n.children[a].hidden;)a+=1;else if(a<o)for(;a>0&&n.children[a].hidden;)a-=1;return this.toggleAttribute("navigating",!0),{dstRow:n.children[a]}}let d=!1;if(s){let c=Ee(s);if(n===this.$.items){let h=i._item,{item:u}=this._dataProviderController.getFlatIndexContext(a);c?d=e===0:d=e===1&&this._isDetailsOpened(h)||e===-1&&a!==o&&this._isDetailsOpened(u),d!==c&&(e===1&&d||e===-1&&!d)&&(a=o)}}return this.__ensureFlatIndexInViewport(a),this._focusedItemIndex=a,this.toggleAttribute("navigating",!0),{dstRow:[...n.children].find(c=>!c.hidden&&c.index===a),dstIsRowDetails:d}}_onCellNavigation(e,i,s){let o=e.parentNode,{dstRow:n,dstIsRowDetails:l}=this.__navigateRows(s,o,e);if(!n)return;let a=Ee(e),d=o.parentNode;if(this._focusedColumnOrder===void 0&&(a?this._focusedColumnOrder=0:this._focusedColumnOrder=e._column._order),l)[...n.children].find(Ee).focus();else{let c=this.__getIndexInGroup(n,this._focusedItemIndex),h=this._getColumns(d,c).filter(x=>!x.hidden),u=h.map(x=>x._order).sort((x,H)=>x-H),f=u.length-1,_=u.indexOf(u.slice(0).sort((x,H)=>Math.abs(x-this._focusedColumnOrder)-Math.abs(H-this._focusedColumnOrder))[0]),b=s===0&&a?_:Math.max(0,Math.min(_+i,f));b!==_&&(this._focusedColumnOrder=void 0);let N=h.find(x=>x._order===u[b]),R;if(this.$.items.contains(e)){let x=[...this.$.sizer.children].find(H=>H._column===N);this._lazyColumns&&(this.__isColumnInViewport(x._column)||x.scrollIntoView(),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition()),R=[...n.children].find(H=>H._column===x._column),this._scrollHorizontallyToCell(R)}else R=[...n.children].find(x=>x._column.contains(N)),this._scrollHorizontallyToCell(R);R.focus({preventScroll:!0})}}_onInteractionKeyDown(e,i){let s=e.composedPath()[0],o=s.localName==="input"&&!/^(button|checkbox|color|file|image|radio|range|reset|submit)$/iu.test(s.type),n;switch(i){case"Enter":n=this.interacting?!o:!0;break;case"Escape":n=!1;break;case"F2":n=!this.interacting;break;default:break}let{cell:l}=this._getGridEventLocation(e);if(this.interacting!==n&&l!==null)if(n){let a=l._content.querySelector("[focus-target]")||[...l._content.querySelectorAll("*")].find(d=>this._isFocusable(d));a&&(e.preventDefault(),a.focus(),this._setInteracting(!0),this.toggleAttribute("navigating",!1))}else e.preventDefault(),this._focusedColumnOrder=void 0,l.focus(),this._setInteracting(!1),this.toggleAttribute("navigating",!0);i==="Escape"&&this._hideTooltip(!0)}_predictFocusStepTarget(e,i){this._debounceColumnContentVisibility?.flush();let s=[this.$.table,this._headerFocusable,this.__emptyState?this.$.emptystatecell:this._itemsFocusable,this._footerFocusable,this.$.focusexit],o=s.indexOf(e);for(o+=i;o>=0&&o<=s.length-1;){let a=s[o];if(a&&!this.__rowFocusMode&&(a=s[o].parentNode),!a||a.hidden)o+=i;else break}let n=s[o],l=ct(n?.parentElement)?n.parentElement:n;if(n&&!this.__isHorizontallyInViewport(l)){let a=this._getColumnsInOrder().find(d=>this.__isColumnInViewport(d));a&&(n===this._headerFocusable?n=a._headerCell:n===this._itemsFocusable?n=[...l.parentElement.children].find(c=>c._column===a):n===this._footerFocusable&&(n=a._footerCell))}return n}_onTabKeyDown(e){let i=this._predictFocusStepTarget(e.composedPath()[0],e.shiftKey?-1:1);i&&(e.stopPropagation(),i===this._itemsFocusable&&(this.__ensureFlatIndexInViewport(this._focusedItemIndex),this.__updateItemsFocusable(),i=this._itemsFocusable),i.focus(),i!==this.$.table&&i!==this.$.focusexit&&e.preventDefault(),this.toggleAttribute("navigating",!0))}_onSpaceKeyDown(e){e.preventDefault();let i=e.composedPath()[0],s=Qt(i);(s||!i._content||!i._content.firstElementChild)&&this.dispatchEvent(new CustomEvent(s?"row-activate":"cell-activate",{detail:{model:this.__getRowModel(s?i:i.parentElement)}}))}_onKeyUp(e){if(!/^( |SpaceBar)$/u.test(e.key)||this.interacting)return;e.preventDefault();let i=e.composedPath()[0],s=i._content?.firstElementChild||i,o=this.hasAttribute("navigating"),n=new MouseEvent("click",{shiftKey:e.shiftKey,bubbles:!0,composed:!0,cancelable:!0});n.skipCellActivate=s===i,s.dispatchEvent(n),this.toggleAttribute("navigating",o)}_onFocusIn(e){this._isMousedown||this.toggleAttribute("navigating",!0);let i=e.composedPath()[0];i===this.$.table||i===this.$.focusexit?(this._isMousedown||this._predictFocusStepTarget(i,i===this.$.table?1:-1).focus(),this._setInteracting(!1)):this._detectInteracting(e)}_onFocusOut(e){this.toggleAttribute("navigating",!1),this._detectInteracting(e),this._hideTooltip(),this._focusedCell=null}_onContentFocusIn(e){let{section:i,cell:s,row:o}=this._getGridEventLocation(e);if(!(!s&&!this.__rowFocusMode)&&(this._detectInteracting(e),i&&(s||o)))if(this._activeRowGroup=i,i===this.$.header?this._headerFocusable=this.__getFocusable(o,s):i===this.$.items?(this._itemsFocusable=this.__getFocusable(o,s),this._focusedItemIndex=o.index):i===this.$.footer&&(this._footerFocusable=this.__getFocusable(o,s)),s){let n=this.getEventContext(e);this.__pendingBodyCellFocus=this.loading&&n.section==="body",!this.__pendingBodyCellFocus&&s!==this.$.emptystatecell&&s.dispatchEvent(new CustomEvent("cell-focus",{bubbles:!0,composed:!0,detail:{context:n}})),this._focusedCell=s._focusButton||s,ne()&&e.target===s&&this._showTooltip(e)}else this._focusedCell=null}__dispatchPendingBodyCellFocus(){this.__pendingBodyCellFocus&&this.shadowRoot.activeElement===this._itemsFocusable&&this._itemsFocusable.dispatchEvent(new Event("focusin",{bubbles:!0,composed:!0}))}__getFocusable(e,i){return this.__rowFocusMode?e:i._focusButton||i}_detectInteracting(e){let i=e.composedPath().some(s=>s.localName==="slot"&&this.shadowRoot.contains(s));this._setInteracting(i),this.__updateHorizontalScrollPosition()}_updateGridSectionFocusTarget(e){if(!e)return;let i=this._getGridSectionFromFocusTarget(e),s=this.interacting&&i===this._activeRowGroup;e.tabIndex=s?-1:0}_preventScrollerRotatingCellFocus(){this._activeRowGroup===this.$.items&&(this.__preventScrollerRotatingCellFocusDebouncer=g.debounce(this.__preventScrollerRotatingCellFocusDebouncer,B,()=>{let e=this._activeRowGroup===this.$.items;this._getRenderedRows().some(s=>s.index===this._focusedItemIndex)?(this.__updateItemsFocusable(),e&&!this.__rowFocusMode&&(this._focusedCell=this._itemsFocusable),this._navigatingIsHidden&&(this.toggleAttribute("navigating",!0),this._navigatingIsHidden=!1)):e&&(this._focusedCell=null,this.hasAttribute("navigating")&&(this._navigatingIsHidden=!0,this.toggleAttribute("navigating",!1)))}))}_getColumns(e,i){let s=this._columnTree.length-1;return e===this.$.header?s=i:e===this.$.footer&&(s=this._columnTree.length-1-i),this._columnTree[s]}__isValidFocusable(e){return this.$.table.contains(e)&&e.offsetHeight}_resetKeyboardNavigation(){if(!this.$&&this.performUpdate&&this.performUpdate(),["header","footer"].forEach(e=>{if(!this.__isValidFocusable(this[`_${e}Focusable`])){let i=[...this.$[e].children].find(o=>o.offsetHeight),s=i?[...i.children].find(o=>!o.hidden):null;i&&s&&(this[`_${e}Focusable`]=this.__getFocusable(i,s))}}),!this.__isValidFocusable(this._itemsFocusable)&&this.$.items.firstElementChild){let e=this.__getFirstVisibleItem(),i=e?[...e.children].find(s=>!s.hidden):null;i&&e&&(this._focusedColumnOrder=void 0,this._itemsFocusable=this.__getFocusable(e,i))}else this.__updateItemsFocusable()}_scrollHorizontallyToCell(e){if(e.hasAttribute("frozen")||e.hasAttribute("frozen-to-end")||Ee(e))return;let i=e.getBoundingClientRect(),s=e.parentNode,o=Array.from(s.children).indexOf(e),n=this.$.table.getBoundingClientRect(),l=this.$.table.clientWidth-this.$.table.offsetWidth,a=n.left-(this.__isRTL?l:0),d=n.right+(this.__isRTL?0:l);for(let c=o-1;c>=0;c--){let h=s.children[c];if(!(h.hasAttribute("hidden")||Ee(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){a=h.getBoundingClientRect().right;break}}for(let c=o+1;c<s.children.length;c++){let h=s.children[c];if(!(h.hasAttribute("hidden")||Ee(h))&&(h.hasAttribute("frozen")||h.hasAttribute("frozen-to-end"))){d=h.getBoundingClientRect().left;break}}i.left<a&&(this.$.table.scrollLeft+=i.left-a),i.right>d&&(this.$.table.scrollLeft+=i.right-d)}_getGridEventLocation(e){let i=e.__composedPath||e.composedPath(),s=i.indexOf(this.$.table),o=s>=1?i[s-1]:null,n=s>=2?i[s-2]:null,l=s>=3?i[s-3]:null;return{section:o,row:n,cell:l}}_getGridSectionFromFocusTarget(e){return e===this._headerFocusable?this.$.header:e===this._itemsFocusable?this.$.items:e===this._footerFocusable?this.$.footer:null}};var Do=r=>class extends r{static get properties(){return{__hostVisible:{type:Boolean,value:!1},__tableRect:Object,__headerRect:Object,__itemsRect:Object,__footerRect:Object}}ready(){super.ready();let t=new ResizeObserver(e=>{e.findLast(({target:a})=>a===this)&&(this.__hostVisible=this.checkVisibility());let s=e.findLast(({target:a})=>a===this.$.table);s&&(this.__tableRect=s.contentRect);let o=e.findLast(({target:a})=>a===this.$.header);o&&(this.__headerRect=o.contentRect);let n=e.findLast(({target:a})=>a===this.$.items);n&&(this.__itemsRect=n.contentRect);let l=e.findLast(({target:a})=>a===this.$.footer);l&&(this.__footerRect=l.contentRect)});t.observe(this),t.observe(this.$.table),t.observe(this.$.header),t.observe(this.$.items),t.observe(this.$.footer)}};var Lo=r=>class extends r{static get properties(){return{detailsOpenedItems:{type:Array,value:()=>[],sync:!0},rowDetailsRenderer:{type:Function,sync:!0},__detailsOpenedKeys:{type:Object,computed:"__computeDetailsOpenedKeys(itemIdPath, detailsOpenedItems)"}}}static get observers(){return["_detailsOpenedItemsChanged(detailsOpenedItems, rowDetailsRenderer, itemIdPath)","_rowDetailsRendererChanged(rowDetailsRenderer)"]}ready(){super.ready(),this._detailsCellResizeObserver=new ResizeObserver(e=>{e.forEach(({target:i})=>{this._updateDetailsCellHeight(i.parentElement)})})}_rowDetailsRendererChanged(e){this._columnTree&&this._getRenderedRows().forEach(i=>{(!!i.querySelector(".details-cell")!==!!e||i.hasAttribute("details-opened"))&&this.__updateRow(i)})}_detailsOpenedItemsChanged(e,i){this._getRenderedRows().forEach(s=>{s.hasAttribute("details-opened")!==!!(i&&this._isDetailsOpened(s._item))&&this.__updateRow(s)})}_updateDetailsCellHeight(e){this.__updateDetailsRowPadding(e),requestAnimationFrame(()=>this.__updateDetailsRowPadding(e))}__updateDetailsRowPadding(e){let i=e.querySelector(".details-cell");!i||i.hidden?e.style.removeProperty("padding-bottom"):e.style.setProperty("padding-bottom",`${i.offsetHeight}px`)}_isDetailsOpened(e){return this.__detailsOpenedKeys?.has(this.getItemId(e))}__computeDetailsOpenedKeys(e,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}openItemDetails(e){this._isDetailsOpened(e)||(this.detailsOpenedItems=[...this.detailsOpenedItems,e])}closeItemDetails(e){this._isDetailsOpened(e)&&(this.detailsOpenedItems=this.detailsOpenedItems.filter(i=>!this._itemsEqual(i,e)))}};function Fo(r,t){let{scrollLeft:e}=r;return t!=="rtl"?e:r.scrollWidth-r.clientWidth+e}var Jt=class{#e;#t;#i;constructor(t,e){this.host=t,this.scrollTarget=e||t}hostConnected(){this.initialized||(this.initialized=!0,this.observe())}observe(){let{host:t}=this;this.#e=new ResizeObserver(()=>this.#r()),this.#e.observe(t),[...t.children].forEach(e=>{this.#e.observe(e)}),this.#t=new MutationObserver(e=>{e.forEach(({addedNodes:i,removedNodes:s})=>{i.forEach(o=>{o.nodeType===Node.ELEMENT_NODE&&this.#e.observe(o)}),s.forEach(o=>{o.nodeType===Node.ELEMENT_NODE&&this.#e.unobserve(o)}),i.length===0&&s.length>0&&this.#s({sync:!0})})}),this.#t.observe(t,{childList:!0}),this.scrollTarget.addEventListener("scroll",this.#o)}#r(){this.#s({sync:!1})}#o=()=>{this.#s({sync:!0})};#s({sync:t}){cancelAnimationFrame(this.#i);let e=this.#n();t?this.#a(e):this.#i=requestAnimationFrame(()=>this.#a(e))}#n(){let t=this.scrollTarget,e="";t.scrollTop>0&&(e+=" top"),Math.ceil(t.scrollTop)<Math.ceil(t.scrollHeight-t.clientHeight)&&(e+=" bottom");let i=Math.abs(t.scrollLeft);return i>0&&(e+=" start"),Math.ceil(i)<Math.ceil(t.scrollWidth-t.clientWidth)&&(e+=" end"),{overflow:e.trim()}}#a({overflow:t}){z(this.host,"overflow",t)}};var No={SCROLLING:500,UPDATE_CONTENT_VISIBILITY:100},Bo=r=>class extends r{static get properties(){return{columnRendering:{type:String,value:"eager",sync:!0},_frozenCells:{type:Array,value:()=>[]},_frozenToEndCells:{type:Array,value:()=>[]}}}static get observers(){return["__columnRenderingChanged(_columnTree, columnRendering)"]}get _scrollLeft(){return this.$.table.scrollLeft}get _lazyColumns(){return this.columnRendering==="lazy"}ready(){super.ready(),this.scrollTarget=this.$.table,this.$.items.addEventListener("focusin",e=>{let i=e.composedPath(),s=i[i.indexOf(this.$.items)-1];if(s&&!this._isMousedown){let o=this.$.table.clientHeight,n=this.$.header.clientHeight,l=this.$.footer.clientHeight,a=o-n-l,c=s.clientHeight>a?i[0]:s;this.__scrollIntoViewport(c)}}),this.$.table.addEventListener("scroll",()=>this._afterScroll()),this.__overflowController=new Jt(this,this.$.table),this.addController(this.__overflowController)}updated(e){super.updated(e),e.has("dir")&&([this.$.header,this.$.items,this.$.footer,...this._frozenToEndCells].forEach(i=>{i.style.transform=""}),this.__updateColumnsBodyContentHidden(),this.__updateHorizontalScrollPosition())}scrollToIndex(...e){if(!this.clientHeight||!this._columnTree){this.__pendingScrollToIndexes=e;return}let i;for(;i!==(i=this._dataProviderController.getFlatIndexByPath(e));)this._scrollToFlatIndex(i);this._dataProviderController.isLoading()&&(this.__pendingScrollToIndexes=e)}_scrollToFlatIndex(e){e=Math.min(this._flatSize-1,Math.max(0,e)),this.__virtualizer.scrollToIndex(e);let i=[...this.$.items.children].find(s=>s.index===e);this.__scrollIntoViewport(i)}scrollToColumn(e){if(!this._columnTree){this.__pendingScrollToColumn=e;return}let i=this._getColumnsInOrder(),s;if(typeof e=="number"){if(s=i[e],!s){console.warn(`Column index ${e} is out of bounds`);return}}else if(s=e,!i.includes(s)){console.warn("Column is not a visible column of this grid");return}s.frozen||s.frozenToEnd||(this._scrollHorizontallyToCell(s._headerCell),this.__updateHorizontalScrollPosition(),this.__updateColumnsBodyContentHidden())}__scrollToPendingIndexes(){if(this.__pendingScrollToIndexes){let e=this.__pendingScrollToIndexes;delete this.__pendingScrollToIndexes,this.scrollToIndex(...e)}}__scrollToPendingColumn(){if(this.__pendingScrollToColumn!==void 0){let e=this.__pendingScrollToColumn;delete this.__pendingScrollToColumn,this.scrollToColumn(e)}}__scrollIntoViewport(e){if(!e)return;let i=e.getBoundingClientRect(),s=getComputedStyle(e),o=i.top+parseInt(s.scrollMarginTop||0),n=i.bottom+parseInt(s.scrollMarginBottom||0),l=this.$.footer.getBoundingClientRect().top,a=this.$.header.getBoundingClientRect().bottom;n>l?this.$.table.scrollTop+=n-l:o<a&&(this.$.table.scrollTop-=a-o)}_scheduleScrolling(){this.$.scroller.toggleAttribute("scrolling",!0),this._debounceScrolling=g.debounce(this._debounceScrolling,L.after(No.SCROLLING),()=>{this.$.scroller.toggleAttribute("scrolling",!1)})}_afterScroll(){this.__updateHorizontalScrollPosition(),this.hasAttribute("reordering")||this._scheduleScrolling(),this.hasAttribute("navigating")||this._hideTooltip(!0),this._debounceColumnContentVisibility=g.debounce(this._debounceColumnContentVisibility,L.after(No.UPDATE_CONTENT_VISIBILITY),()=>{this._lazyColumns&&this.__cachedScrollLeft!==this._scrollLeft&&(this.__cachedScrollLeft=this._scrollLeft,this.__updateColumnsBodyContentHidden())})}__updateColumnsBodyContentHidden(){if(!this._columnTree||!this._areSizerCellsAssigned())return;this.__scrollToPendingColumn();let e=this._getColumnsInOrder(),i=[];if(e.forEach(s=>{let o=this._lazyColumns&&!this.__isColumnInViewport(s);s._bodyContentHidden!==o&&i.push(s),s._bodyContentHidden=o}),i.length>0&&([...this.$.items.children].forEach(s=>{this.__updateRow(s,{skipRenderers:!0})}),i.forEach(s=>{s.performUpdate?.()}),this._frozenCellsChanged()),this._lazyColumns){let s=[...e].reverse().find(l=>l.frozen),o=this.__getColumnEnd(s),n=e.find(l=>!l.frozen&&!l._bodyContentHidden);this.__lazyColumnsStart=this.__getColumnStart(n)-o,this.$.items.style.setProperty("--_grid-lazy-columns-start",`${this.__lazyColumnsStart}px`),this._resetKeyboardNavigation()}}__getColumnEnd(e){return e?e._sizerCell.offsetLeft+(this.__isRTL?0:e._sizerCell.offsetWidth):this.__isRTL?this.$.table.clientWidth:0}__getColumnStart(e){return e?e._sizerCell.offsetLeft+(this.__isRTL?e._sizerCell.offsetWidth:0):this.__isRTL?this.$.table.clientWidth:0}__isColumnInViewport(e){return e.frozen||e.frozenToEnd?!0:this.__isHorizontallyInViewport(e._sizerCell)}__isHorizontallyInViewport(e){return e.offsetLeft+e.offsetWidth>=this._scrollLeft&&e.offsetLeft<=this._scrollLeft+this.clientWidth}__columnRenderingChanged(e,i){z(this.$.scroller,"column-rendering",i!=="eager"&&i),this.__updateColumnsBodyContentHidden()}_frozenCellsChanged(){this._debouncerCacheElements=g.debounce(this._debouncerCacheElements,$,()=>{Array.from(this.shadowRoot.querySelectorAll(".cell")).forEach(e=>{e.style.transform=""}),this._frozenCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen]")),this._frozenToEndCells=Array.prototype.slice.call(this.$.table.querySelectorAll("[frozen-to-end]")),this.__updateHorizontalScrollPosition()}),this._debounceUpdateFrozenColumn()}_debounceUpdateFrozenColumn(){this.__debounceUpdateFrozenColumn=g.debounce(this.__debounceUpdateFrozenColumn,$,()=>this._updateFrozenColumn())}_updateFrozenColumn(){if(!this._columnTree)return;let e=this._columnTree.at(-1).slice(0);e.sort((o,n)=>o._order-n._order);let i,s;for(let o=0;o<e.length;o++){let n=e[o];n._lastFrozen=!1,n._firstFrozenToEnd=!1,s===void 0&&n.frozenToEnd&&!n.hidden&&(s=o),n.frozen&&!n.hidden&&(i=o)}i!==void 0&&(e[i]._lastFrozen=!0),s!==void 0&&(e[s]._firstFrozenToEnd=!0),this.__updateColumnsBodyContentHidden()}__updateHorizontalScrollPosition(){if(!this._columnTree)return;let e=this.$.table.scrollWidth,i=this.$.table.clientWidth,s=Math.max(0,this.$.table.scrollLeft),o=Fo(this.$.table,this.getAttribute("dir")),n=`translate(${-s}px, 0)`;this.$.header.style.transform=n,this.$.footer.style.transform=n,this.$.items.style.transform=n;let l=this.__isRTL?o+i-e:s;this.__horizontalScrollPosition=l;let a=`translate(${l}px, 0)`;this._frozenCells.forEach(b=>{b.style.transform=a});let d=this.__isRTL?o:s+i-e,c=`translate(${d}px, 0)`,h=c;if(this._lazyColumns&&this._areSizerCellsAssigned()){let b=this._getColumnsInOrder(),N=[...b].reverse().find(ue=>!ue.frozenToEnd&&!ue._bodyContentHidden),R=this.__getColumnEnd(N),x=b.find(ue=>ue.frozenToEnd),H=this.__getColumnStart(x);h=`translate(${d+(H-R)+this.__lazyColumnsStart}px, 0)`}this._frozenToEndCells.forEach(b=>{this.$.items.contains(b)?b.style.transform=h:b.style.transform=c});let u=this.shadowRoot.querySelector(".row:focus");u&&this.__updateRowScrollPositionProperty(u);let f=this.$.header.querySelector(".last-header-row");f&&this.__updateRowScrollPositionProperty(f);let _=this.$.footer.querySelector(".first-footer-row");_&&this.__updateRowScrollPositionProperty(_)}__updateRowScrollPositionProperty(e){if(!(e instanceof HTMLTableRowElement))return;let i=`${this.__horizontalScrollPosition}px`;e.style.getPropertyValue("--_grid-horizontal-scroll-position")!==i&&e.style.setProperty("--_grid-horizontal-scroll-position",i)}_areSizerCellsAssigned(){return this._getColumnsInOrder().every(e=>e._sizerCell)}};var Ho=r=>class extends r{static get properties(){return{selectedItems:{type:Object,notify:!0,value:()=>[],sync:!0},isItemSelectable:{type:Function,sync:!0},__selectedKeys:{type:Object,computed:"__computeSelectedKeys(itemIdPath, selectedItems)"}}}static get observers(){return["__selectedItemsChanged(itemIdPath, selectedItems, isItemSelectable)"]}_isSelected(e){return this.__selectedKeys.has(this.getItemId(e))}__isItemSelectable(e){return!this.isItemSelectable||!e?!0:this.isItemSelectable(e)}selectItem(e){this._isSelected(e)||(this.selectedItems=[...this.selectedItems,e])}deselectItem(e){this._isSelected(e)&&(this.selectedItems=this.selectedItems.filter(i=>!this._itemsEqual(i,e)))}updated(e){super.updated(e),e.has("isItemSelectable")&&this.dispatchEvent(new CustomEvent("is-item-selectable-changed"))}__selectedItemsChanged(){this._getRenderedRows().forEach(e=>{(e.hasAttribute("selected")!==this._isSelected(e._item)||e.hasAttribute("nonselectable")!==!this.__isItemSelectable(e._item))&&this.__updateRow(e)})}__computeSelectedKeys(e,i){let s=i||[],o=new Set;return s.forEach(n=>{o.add(this.getItemId(n))}),o}};var Vo="prepend",jo=r=>class extends r{static get properties(){return{multiSort:{type:Boolean,value:!1},multiSortPriority:{type:String,value:()=>Vo},multiSortOnShiftClick:{type:Boolean,value:!1},_sorters:{type:Array,value:()=>[]},_previousSorters:{type:Array,value:()=>[]}}}static setDefaultMultiSortPriority(e){Vo=["append","prepend"].includes(e)?e:"prepend"}ready(){super.ready(),this.addEventListener("sorter-changed",this._onSorterChanged)}_onSorterChanged(e){let i=e.target;e.stopPropagation(),i._grid=this,this.__updateSorter(i,e.detail.shiftClick,e.detail.fromSorterClick),this.__applySorters()}__removeSorters(e){e.length!==0&&(this._sorters=this._sorters.filter(i=>!e.includes(i)),this.__applySorters())}__updateSortOrders(){this._sorters.forEach(i=>{i._order=null});let e=this._getActiveSorters();e.length>1&&e.forEach((i,s)=>{i._order=s})}__updateSorter(e,i,s){if(!e.direction&&!this._sorters.includes(e))return;e._order=null;let o=this._sorters.filter(n=>n!==e);this.multiSort&&(!this.multiSortOnShiftClick||!s)||this.multiSortOnShiftClick&&i?this.multiSortPriority==="append"?this._sorters=[...o,e]:this._sorters=[e,...o]:(e.direction||this.multiSortOnShiftClick)&&(this._sorters=e.direction?[e]:[],o.forEach(n=>{n._order=null,n.direction=null}))}__applySorters(){this.__updateSortOrders(),this.dataProvider&&this.isAttached&&JSON.stringify(this._previousSorters)!==JSON.stringify(this._mapSorters())&&this.__debounceClearCache(),this.__a11yUpdateSorters(),this._previousSorters=this._mapSorters()}_getActiveSorters(){return this._sorters.filter(e=>e.direction&&e.isConnected)}_mapSorters(){return this._getActiveSorters().map(e=>({path:e.path,direction:e.direction}))}};var Uo=r=>class extends r{static get properties(){return{cellPartNameGenerator:{type:Function,sync:!0}}}static get observers(){return["__cellPartNameGeneratorChanged(cellPartNameGenerator)"]}__cellPartNameGeneratorChanged(){this.generateCellPartNames()}generateCellPartNames(){X(this.$.items,e=>{e.hidden||this.__renderBodyRow(e)})}};var Wo=r=>class extends To(yo(ko(zo(fo(Eo(mo(Bo(Ho(jo(Lo(Oo(_o(Ro(Ao(Io(Po($o(Uo(Be(Do(r))))))))))))))))))))){#e=[];static get observers(){return["_columnTreeChanged(_columnTree)","_flatSizeChanged(_flatSize, __virtualizer, _hasData, _columnTree)"]}static get properties(){return{_safari:{type:Boolean,value:oe},_ios:{type:Boolean,value:pe},_android:{type:Boolean,value:Ye},_touchDevice:{type:Boolean,value:Ae},allRowsVisible:{type:Boolean,value:!1,reflectToAttribute:!0},isAttached:{value:!1},__hasEmptyStateContent:{type:Boolean,value:!1},__emptyState:{type:Boolean,computed:"__computeEmptyState(_flatSize, __hasEmptyStateContent)"}}}get _firstVisibleIndex(){return this.__getFirstVisibleItem()?.index}get _lastVisibleIndex(){return this.__getLastVisibleItem()?.index}constructor(){super(),this.__onCellMouseEnter=this.__onCellMouseEnter.bind(this),this.__onCellMouseLeave=this.__onCellMouseLeave.bind(this),this.__onCellMouseDown=this.__onCellMouseDown.bind(this),this.__onCellKeyDown=this.__onCellKeyDown.bind(this)}connectedCallback(){super.connectedCallback(),this.isAttached=!0,this.__virtualizer.hostConnected()}disconnectedCallback(){super.disconnectedCallback(),this.isAttached=!1,this._hideTooltip(!0)}__getFirstVisibleItem(){return this._getRenderedRows().find(t=>this._isInViewport(t))}__getLastVisibleItem(){return this._getRenderedRows().reverse().find(t=>this._isInViewport(t))}_isInViewport(t){let e=this.$.table.getBoundingClientRect(),i=t.getBoundingClientRect(),s=this.$.header.getBoundingClientRect().height,o=this.$.footer.getBoundingClientRect().height;return i.bottom>e.top+s&&i.top<e.bottom-o}_getRenderedRows(){return Array.from(this.$.items.children).filter(t=>!t.hidden).sort((t,e)=>t.index-e.index)}_getRowContainingNode(t){return Ue(t)?.parentElement}_isItemAssignedToRow(t,e){let i=this.__getRowModel(e);return this.getItemId(t)===this.getItemId(i.item)}ready(){super.ready(),Bt(this,""),Bt(this.$.scroller,""),this.__virtualizer=new qt({createElements:t=>this.__createVirtualizerElements(t),updateElement:(t,e)=>{this.__updateVirtualizerElement(t,e)},scrollContainer:this.$.items,scrollTarget:this.$.table,reorderElements:!0,__disableHeightPlaceholder:!0}),this._tooltipController=new O(this),this.addController(this._tooltipController),this._tooltipController.setManual(!0),this.__emptyStateContentObserver=new te(this.$.emptystateslot,({currentNodes:t})=>{this.$.emptystatecell._content=t[0],this.__hasEmptyStateContent=!!this.$.emptystatecell._content})}updated(t){super.updated(t),t.has("__hostVisible")&&!t.get("__hostVisible")&&(this._resetKeyboardNavigation(),requestAnimationFrame(()=>this.__scrollToPendingIndexes())),(t.has("__headerRect")||t.has("__footerRect")||t.has("__itemsRect"))&&setTimeout(()=>this.__updateMinHeight()),t.has("__tableRect")&&(setTimeout(()=>this.__updateColumnsBodyContentHidden()),this.__updateHorizontalScrollPosition())}__getBodyCellCoordinates(t){if(this.$.items.contains(t)&&t.localName==="td")return{item:t.parentElement._item,column:t._column}}__focusBodyCell({item:t,column:e}){let i=this._getRenderedRows().find(o=>o._item===t);(i&&[...i.children].find(o=>o._column===e))?.focus()}_focusFirstVisibleRow(){let t=this.__getFirstVisibleItem();this.__rowFocusMode=!0,t.focus()}_flatSizeChanged(t,e,i,s){if(e&&i&&s){let o=this.shadowRoot.activeElement,n=this.__getBodyCellCoordinates(o),l=e.size||0;e.size=t,e.update(l-1,l-1),t<l&&e.update(t-1,t-1),n&&o.parentElement.hidden&&this.__focusBodyCell(n),this._resetKeyboardNavigation()}}__createVirtualizerElements(t){let e=[];for(let i=0;i<t;i++){let s=this.__createBodyRow();this._columnTree&&this.__renderBodyRow(s),e.push(s)}return this._columnTree?.at(-1).forEach(i=>{i.performUpdate?.()}),e}__onCellKeyDown(t){t.currentTarget._column?.__onCellKeyDown?.(t)}__onCellMouseEnter(t){!Ye&&!pe&&!this.$.scroller.hasAttribute("scrolling")&&this._showTooltip(t)}__onCellMouseLeave(){!Ye&&!pe&&this._hideTooltip()}__onCellMouseDown(){!Ye&&!pe&&this._hideTooltip(!0)}__updateVirtualizerElement(t,e){this._preventScrollerRotatingCellFocus(t,e),this._columnTree&&(t.index=e,this.__ensureRowItem(t),this.__ensureRowHierarchy(t),this.__updateRow(t))}_columnTreeChanged(t){let e=t.at(-1);e.filter(i=>!this.#e.includes(i)).forEach(i=>{i._cells=[]}),this.#e=e,this._renderColumnTree(),this.__updateColumnsBodyContentHidden()}__computeEmptyState(t,e){return t===0&&e}_renderColumnTree(){this._debouncerHiddenChanged?.cancel(),this.__renderBodyDebouncer?.cancel(),X(this.$.items,t=>{this.__updateRow(t)}),this.__renderHeaderFooter(),this.__renderSizer(),this._columnTree.at(-1).forEach(t=>{t._cells=[...t._cells??[]],t.performUpdate?.()}),this.__updateHorizontalScrollPosition(),this.__a11yUpdateHeaderRows(),this.__a11yUpdateFooterRows(),this.__updateHeaderAndFooter()}__updateRow(t,{skipRenderers:e=!1}={}){let i=this.__getRowItem(t);if(i&&(t._item=i),this.__renderBodyRow(t),!i)return;let s=this.__getRowModel(t);this.__a11yUpdateRowSelected(t,s.selected),this._filterDragAndDrop(t,s),this.__updateDragSourceParts(t,s),e||X(t,o=>{if(!(o._column&&!o._column.isConnected)&&o._renderer){let n=o._column||this;o._renderer.call(n,o._content,n,s)}}),this._updateDetailsCellHeight(t),this.__a11yUpdateRowExpanded(t,s.expanded)}__getRowModel(t){return{index:t.index,item:t._item,level:this.__getRowLevel(t),expanded:this._isExpanded(t._item),selected:this._isSelected(t._item),hasChildren:this._hasChildren(t._item),detailsOpened:!!this.rowDetailsRenderer&&this._isDetailsOpened(t._item)}}_showTooltip(t){if(this._tooltipController.node?.isConnected){let i=t.target;this._tooltipController.setTarget(i),this._tooltipController.setContext(this.getEventContext(t)),this._tooltipController.open({focus:t.type==="focusin",hover:t.type==="mouseenter"})}}_hideTooltip(t){this._tooltipController.close(t)}requestContentUpdate(){this.__updateHeaderAndFooter(),this.__updateVisibleRows()}__updateHeaderAndFooter(){(this._columnTree||[]).forEach(t=>{t.forEach(e=>{e._renderHeaderAndFooter&&e._renderHeaderAndFooter()})})}__updateVisibleRows(t,e){this.__virtualizer?.update(t,e)}__updateMinHeight(){let e=this.$.header.clientHeight,i=this.$.footer.clientHeight,s=this.$.table.offsetHeight-this.$.table.clientHeight,o=e+36+i+s;this.__minHeightStyleSheet||(this.__minHeightStyleSheet=new CSSStyleSheet,this.shadowRoot.adoptedStyleSheets.push(this.__minHeightStyleSheet)),this.__minHeightStyleSheet.replaceSync(`:host { --_grid-min-height: ${o}px; }`)}};var qa={selectAll:"Select All",selectAllUnavailable:"Select All unavailable",selectRow:"Select Row {rowHeader}",sorter:"Sort by {column}"},kr=class extends Wo(Re(P(T(S(E(y)))))){static get is(){return"vaadin-grid"}static get styles(){return[Qs,Ve]}static get defaultI18n(){return qa}get i18n(){return super.i18n}set i18n(t){super.i18n=t}render(){return m`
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
    `}};C(kr);var Te=class extends M{constructor(t){if(super(t),this.it=p,t.type!==F.CHILD)throw Error(this.constructor.directiveName+"() can only be used in child bindings")}render(t){if(t===p||t==null)return this._t=void 0,this.it=t;if(t===A)return t;if(typeof t!="string")throw Error(this.constructor.directiveName+"() called with a non-string value");if(t===this.it)return this._t;this.it=t;let e=[t];return e.raw=e,this._t={_$litType$:this.constructor.resultType,strings:e,values:[]}}};Te.directiveName="unsafeHTML",Te.resultType=1;var xg=w(Te);var ut=class extends Te{};ut.directiveName="unsafeSVG",ut.resultType=2;var qo=w(ut);function $r(r){let t=p;if(r){let e=r.cloneNode(!0);e.removeAttribute("id"),t=At`${qo(e.outerHTML)}`}return t}function Ga(r){return nt(r,so.SVG)||r===p}function Go(r){let t=r==null||r===""?p:r;return Ga(t)||(console.error("[vaadin-icon] Invalid svg passed, please use Lit svg literal."),t=p),t}var pt={},Ko=new Set;function ei(r,t){return(r||"").replace(`${t}:`,"")}function Xo(r){return r?r.split(":")[0]||"vaadin":void 0}function Ka(r,t,e){let s=(r.children.length===1&&r.firstElementChild.localName==="use"?r.firstElementChild:null)?.getAttribute("href");return s?.startsWith("#")?t[ei(s.slice(1),e)]:null}function Yo(r,t){let e=[...r.querySelectorAll("[id]")],i=e.reduce((o,n)=>{let l=ei(n.id,t);return o[l]=n,o},{}),s={...i};e.forEach(o=>{let n=Ka(o,s,t);n&&(i[ei(o.id,t)]=n)}),r._icons=i}var Zo=r=>class extends r{static get observedAttributes(){return["name","size"]}static get attachedIcons(){return Ko}static getIconset(t){return pt[t]}static getIconSvg(t,e){let i=e||Xo(t),s=this.getIconset(i);if(!t||!s)return{svg:$r(null)};let o=ei(t,i),n=s._icons[o];return{preserveAspectRatio:n?n.getAttribute("preserveAspectRatio"):null,svg:$r(n),size:s.size,viewBox:n?n.getAttribute("viewBox"):null}}static register(t,e,i){if(!pt[t]){let s=document.createElement("vaadin-iconset");s.appendChild(i.content.cloneNode(!0)),pt[t]=s,Yo(s,t),s.size=e,s.name=t}}get name(){return this.__name}set name(t){let e=this.__name;this.__name=t,this.__nameChanged(t,e)}get size(){return this.__size??24}set size(t){this.__size=t}connectedCallback(){["name","size"].forEach(t=>{if(this.hasOwnProperty(t)){let e=this[t];delete this[t],this[t]=e}}),this.style.display="none"}attributeChangedCallback(t,e,i){t==="name"?this.name=i:t==="size"&&(this.size=i==null?null:Number(i))}__updateIcons(t){Ko.forEach(e=>{t===Xo(e.icon)&&e._applyIcon()})}__nameChanged(t,e){e&&delete pt[e],t&&(pt[t]=this,Yo(this,t),this.__updateIcons(t))}};var ft=class extends Zo(HTMLElement){static get is(){return"vaadin-iconset"}};C(ft);var Qo=v`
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
`;var ti=new ResizeObserver(r=>{setTimeout(()=>{r.forEach(t=>{t.target.isConnected&&(t.target.resizables?t.target.resizables.forEach(e=>{e._onResize(t.contentRect)}):t.target._onResize(t.contentRect))})})}),Xa=r=>class extends r{get _observeParent(){return!1}connectedCallback(){if(super.connectedCallback(),ti.observe(this),this._observeParent){let e=this.parentNode instanceof ShadowRoot?this.parentNode.host:this.parentNode;e.resizables||(e.resizables=new Set),e.resizables.size===0&&ti.observe(e),e.resizables.add(this),this.__parent=e}}disconnectedCallback(){super.disconnectedCallback(),ti.unobserve(this);let e=this.__parent;if(this._observeParent&&e){let i=e.resizables;i&&(i.delete(this),i.size===0&&ti.unobserve(e)),this.__parent=null}}_onResize(e){}},Jo=I(Xa);var en=w(class extends M{constructor(r){if(super(r),r.type!==F.CHILD)throw Error("templateContent can only be used in child bindings")}render(r){return this.vt===r?A:(this.vt=r,document.importNode(r.content,!0))}});var Ya="http://www.w3.org/2000/svg",Za=new Set(["svg","g","defs","symbol","use","switch","title","desc","path","rect","circle","ellipse","line","polyline","polygon","text","tspan","textPath","linearGradient","radialGradient","stop","clipPath","mask","pattern","marker","filter","feBlend","feColorMatrix","feComponentTransfer","feComposite","feConvolveMatrix","feDiffuseLighting","feDisplacementMap","feDistantLight","feDropShadow","feFlood","feFuncA","feFuncB","feFuncG","feFuncR","feGaussianBlur","feMerge","feMergeNode","feMorphology","feOffset","fePointLight","feSpecularLighting","feSpotLight","feTile","feTurbulence","animate","animateTransform"]),Qa=new Set(["d","fill","opacity","r","stroke","stroke-dasharray","stroke-dashoffset","transform"]),Ja=/(?:url|src)\s*\((?!\s*['"]?#)|image-set|cross-fade|\bimage\s*\(|element\s*\(/iu;function el(r){return r.namespaceURI!==Ya||!Za.has(r.localName)?!1:!r.localName.startsWith("animate")||Qa.has(r.getAttribute("attributeName"))}function tl({name:r,value:t}){return r.startsWith("on")||r.includes(":")&&r!=="xlink:href"?!1:r==="href"||r==="xlink:href"?t.startsWith("#"):!t.includes("\\")&&!Ja.test(t)}function il(r){r.querySelectorAll("*").forEach(t=>{if(!el(t)){t.remove();return}[...t.attributes].forEach(e=>{tl(e)||t.removeAttribute(e.name)})})}function rl(){let r=document.createElement("style");r.textContent=`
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
    `;let t=document.createElement("div");t.classList.add("vaadin-icon-test-element");let e=document.createElement("div");e.attachShadow({mode:"open"}),e.shadowRoot.innerHTML="<slot></slot>",e.append(t.cloneNode()),document.body.append(r,t,e);let i=[...document.querySelectorAll(".vaadin-icon-test-element")].find(s=>getComputedStyle(s,"::before").height!=="2px");return r.remove(),t.remove(),e.remove(),!i}function tn(){return CSS.supports("container-type: inline-size")?oe?!rl():!1:!0}function rn(r){let t=document.createElement("template");t.innerHTML=r;let e=t.content.querySelector("svg");return e?(il(e),t.content.replaceChildren(...e.childNodes),{svg:At`${en(t)}`,svgElement:e}):null}var sl=tn(),sn=r=>sl?class extends Jo(r){static get styles(){return v`
            :host::after,
            :host::before {
              font-size: var(--vaadin-icon-visual-size, var(--_vaadin-font-icon-size));
            }
          `}updated(t){super.updated(t),(t.has("char")||t.has("iconClass")||t.has("ligature"))&&this.__updateFontIconSize()}_onResize(){this.__updateFontIconSize()}__updateFontIconSize(){if(this.char||this.iconClass||this.ligature){let{paddingTop:t,paddingBottom:e,height:i}=getComputedStyle(this),s=parseFloat(i)-parseFloat(t)-parseFloat(e);this.style.setProperty("--_vaadin-font-icon-size",`${s}px`)}}}:r;var Mr=new Map,zr=customElements.get("vaadin-iconset"),on=r=>class extends sn(r){static get properties(){return{icon:{type:String,reflectToAttribute:!0,observer:"__iconChanged",sync:!0},svg:{type:Object,sync:!0},src:{type:String,sync:!0},symbol:{type:String,sync:!0},iconClass:{type:String,reflectToAttribute:!0,sync:!0},char:{type:String,sync:!0},ligature:{type:String,sync:!0},fontFamily:{type:String,observer:"__fontFamilyChanged",sync:!0},size:{type:Number,value:24,sync:!0},__preserveAspectRatio:String,__useRef:String,__viewBox:String,__fill:String,__stroke:String,__strokeWidth:String,__strokeLinecap:String,__strokeLinejoin:String}}static get observers(){return["__fontChanged(iconClass, char, ligature)","__srcChanged(src, symbol)"]}static get observedAttributes(){return[...super.observedAttributes,"class"]}constructor(){super(),this.__fetch=fetch.bind(window)}get __iconClasses(){return this.iconClass?this.iconClass.split(" "):[]}ready(){super.ready(),this._tooltipController=new O(this),this.addController(this._tooltipController)}connectedCallback(){super.connectedCallback(),zr.attachedIcons.add(this)}disconnectedCallback(){super.disconnectedCallback(),zr.attachedIcons.delete(this)}_applyIcon(){let{preserveAspectRatio:t,svg:e,size:i,viewBox:s}=zr.getIconSvg(this.icon);s&&(this.__viewBox=s),t&&(this.__preserveAspectRatio=t),i&&i!==this.size&&(this.size=i),this.svg=e}__iconChanged(t){t?this._applyIcon():this.svg=null}async __srcChanged(t,e){if(this.__useRef=void 0,!t){this.svg=null;return}if(this.icon="",!/^\s*data:/iu.test(t)&&(e||t.includes("#"))){let[i,s]=t.split("#");this.__useRef=`${i}#${e||s}`;return}try{Mr.has(t)||Mr.set(t,this.__fetch(t,{mode:"cors"}).then(o=>{if(!o.ok)throw new Error("Error loading icon");return o.text()}).then(o=>{let n=rn(o);if(!n)throw new Error(`SVG element not found on path: ${t}`);return n}));let{svg:i,svgElement:s}=await Mr.get(t);if(t!==this.src||e!==this.symbol)return;this.svg=i,e&&(this.__useRef=`#${e}`),this.__viewBox=s.getAttribute("viewBox"),this.__fill=s.getAttribute("fill"),this.__stroke=s.getAttribute("stroke"),this.__strokeWidth=s.getAttribute("stroke-width"),this.__strokeLinecap=s.getAttribute("stroke-linecap"),this.__strokeLinejoin=s.getAttribute("stroke-linejoin")}catch(i){console.error(i),this.svg=null}}__fontChanged(t,e,i){this.classList.remove(...this.__addedIconClasses||[]),t&&(this.__addedIconClasses=[...this.__iconClasses],this.classList.add(...this.__addedIconClasses));let s=i;e&&(s=e.length>1?String.fromCodePoint(parseInt(e,16)):e),z(this,"font-icon-content",s),(t||e||i)&&!this.icon&&(this.icon="")}attributeChangedCallback(t,e,i){super.attributeChangedCallback(t,e,i),t==="class"&&this.hasUpdated&&this.__iconClasses.some(s=>!this.classList.contains(s))&&this.classList.add(...this.__iconClasses)}__fontFamilyChanged(t){this.style.fontFamily=`'${t}'`}};var Pr=class extends on(P(T(S(E(y))))){static get is(){return"vaadin-icon"}static get styles(){return[Qo,super.styles].filter(Boolean)}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return m`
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
        <g id="svg-group">${Go(this.svg)}</g>
        <g id="use-group" visibility="${this.__useRef?"visible":"hidden"}">
          <use href="${k(this.__useRef)}" />
        </g>
      </svg>

      <slot name="tooltip"></slot>
    `}};C(Pr);function ol(r,t){return[...t.entries()].every(([e,i])=>r.getAll(e).includes(i))}function Rr(r,t,e={matchNested:!1}){let i=document.baseURI,s=new URL(r,i),o=new URL(t,i),n=s.origin===o.origin,l=e.matchNested?s.pathname===o.pathname||s.pathname.startsWith(`${o.pathname}/`):s.pathname===o.pathname;return n&&l&&ol(s.searchParams,o.searchParams)}var Or={get pathname(){return document.location.pathname},get search(){return document.location.search}};var ii=v`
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
`;var nl=v`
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
`,nn=[ii,Ve,nl];var al={toggle:"Toggle child items"},Dr=class extends K{constructor(t,e){super(t,e,null,{observe:!0,multiple:!0})}initAddedNode(){this.host.requestUpdate()}teardownNode(){this.host.requestUpdate()}},ri=r=>class extends Re(r){static get properties(){return{_itemsCount:{type:Number,value:0}}}static get defaultI18n(){return al}constructor(){super(),this._childrenController=new Dr(this,this._itemsSlotName)}get i18n(){return super.i18n}set i18n(e){super.i18n=e}get _items(){return this._childrenController.nodes}get _itemsSlotName(){return"children"}firstUpdated(){super.firstUpdated(),this.addController(this._childrenController)}willUpdate(e){super.willUpdate(e),this._itemsCount=this._items.length}updated(e){super.updated(e),e.has("_itemsCount")&&this.toggleAttribute("has-children",this._itemsCount>0),(e.has("_itemsCount")||e.has("__effectiveI18n"))&&this._items.forEach(i=>{i.i18n=this.__effectiveI18n})}};var Lr=class r extends ri(Le(P(T(S(E(y)))))){static get is(){return"vaadin-side-nav-item"}static get properties(){return{path:{type:String},pathAliases:{type:Array,value:()=>[]},expanded:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},matchNested:{type:Boolean,value:!1},current:{type:Boolean,value:!1,readOnly:!0,reflectToAttribute:!0},target:{type:String},routerIgnore:{type:Boolean,value:!1},__tooltipText:{type:String}}}static get styles(){return nn}constructor(){super(),this.__boundUpdateCurrent=this.__updateCurrent.bind(this)}get _button(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","listitem")}updated(t){super.updated(t),(t.has("path")||t.has("pathAliases")||t.has("matchNested"))&&this.__updateCurrent(),(t.has("disabled")||t.has("_itemsCount"))&&this._items.forEach(e=>{e.disabled=this.disabled})}connectedCallback(){super.connectedCallback(),this.__updateCurrent(),window.addEventListener("popstate",this.__boundUpdateCurrent),window.addEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.addEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}disconnectedCallback(){super.disconnectedCallback(),window.removeEventListener("popstate",this.__boundUpdateCurrent),window.removeEventListener("vaadin-navigated",this.__boundUpdateCurrent),window.removeEventListener("side-nav-location-changed",this.__boundUpdateCurrent)}render(){return m`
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
    `}ready(){super.ready(),this._tooltipController=new O(this),this._tooltipController.setTarget(this.$.content),this._tooltipController.setAriaTarget(null),this._tooltipController.addEventListener("tooltip-changed",t=>{let{node:e}=t.detail;e?(this.__tooltipText=e.textContent.trim(),e.setAttribute("aria-hidden","true")):this.__tooltipText=""}),this.addController(this._tooltipController)}_onButtonClick(t){t.stopPropagation(),this.__toggleExpanded()}_onContentClick(t){this.path!=null&&!t.composedPath().find(e=>e===this.$.link)?this.$.link.click():this.path==null&&this.hasAttribute("has-children")&&!this.disabled&&this.__toggleExpanded()}__toggleExpanded(){this.expanded=!this.expanded}__updateCurrent(){this._setCurrent(this.__isCurrent()),this.current&&(this.__expandParentItems(),this.expanded=this._items.length>0)}__expandParentItems(){if(this.closest("vaadin-side-nav")?.noAutoExpand)return;let e=this.__getParentItem();e&&(e.__expandParentItems(),e.expanded=!0)}__getParentItem(){return this.parentElement instanceof r?this.parentElement:null}__isCurrent(){if(this.path==null)return!1;let t=`${Or.pathname}${Or.search}`,e={matchNested:this.matchNested};return Rr(t,this.path,e)||this.pathAliases.some(i=>Rr(t,i,e))}};C(Lr);var Fr=new WeakMap;function ll(r){return Fr.has(r)||Fr.set(r,new Set),Fr.get(r)}function dl(r,t){let e=document.createElement("style");e.textContent=r,t===document?document.head.appendChild(e):t.insertBefore(e,t.firstChild)}var hl=r=>class extends r{get slotStyles(){return[]}connectedCallback(){super.connectedCallback(),this.__applySlotStyles()}__applySlotStyles(){let e=this.getRootNode(),i=ll(e);this.slotStyles.forEach(s=>{i.has(s)||(dl(s,e),i.add(s))})}},si=I(hl);var cl=v`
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
`,an=[ii,cl],ln=v`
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
`;var Nr=class extends ri(si(Ne(P(T(S(E(y))))))){static get is(){return"vaadin-side-nav"}static get shadowRootOptions(){return{...y.shadowRootOptions,delegatesFocus:!0}}static get properties(){return{collapsible:{type:Boolean,value:!1,reflectToAttribute:!0},collapsed:{type:Boolean,value:!1,notify:!0,reflectToAttribute:!0},onNavigate:{attribute:!1},location:{observer:"__locationChanged"},noAutoExpand:{type:Boolean,reflectToAttribute:!0,value:!1}}}static get styles(){return an}get slotStyles(){return[ln]}constructor(){super(),this._labelId=`side-nav-label-${le()}`,this.addEventListener("click",this.__onClick)}get _itemsSlotName(){return""}get focusElement(){return this.shadowRoot.querySelector("button")}firstUpdated(){super.firstUpdated(),this.hasAttribute("role")||this.setAttribute("role","navigation")}render(){return m`
      ${this.collapsible?m`
              <button
                part="label"
                @click="${this._onLabelClick}"
                aria-expanded="${!this.collapsed}"
                aria-controls="children"
              >
                <slot name="label" @slotchange="${this._onLabelSlotChange}"></slot>
                <span part="toggle-button" aria-hidden="true"></span>
              </button>
            `:m`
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
    `}_shouldSetFocus(t){return t.composedPath()[0]===this.focusElement}_onLabelClick(){this.collapsible&&this.__toggleCollapsed()}_onLabelSlotChange(){let t=this.querySelector('[slot="label"]');t?(t.id||(t.id=this._labelId),this.setAttribute("aria-labelledby",t.id)):this.removeAttribute("aria-labelledby")}__locationChanged(){window.dispatchEvent(new CustomEvent("side-nav-location-changed"))}__toggleCollapsed(){this.collapsed=!this.collapsed}__onClick(t){if(!this.onNavigate||t.metaKey||t.shiftKey)return;let i=t.composedPath(),s=i.find(a=>a.localName&&a.localName.includes("side-nav-item")),o=i.find(a=>a instanceof HTMLAnchorElement);if(!s||!s.shadowRoot.contains(o)||!(o.href&&o.href.startsWith(location.origin))||s.target==="_blank"||s.routerIgnore)return;this.onNavigate({path:s.path,target:s.target,current:s.current,expanded:s.expanded,pathAliases:s.pathAliases,originalEvent:t})!==!1&&t.preventDefault()}};C(Nr);var dn=v`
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
`;var Br=class extends T(G(S(E(y)))){static get is(){return"vaadin-input-container"}static get styles(){return dn}static get properties(){return{disabled:{type:Boolean,reflectToAttribute:!0},readonly:{type:Boolean,reflectToAttribute:!0},invalid:{type:Boolean,reflectToAttribute:!0}}}render(){return m`
      <slot name="prefix"></slot>
      <slot></slot>
      <slot name="suffix"></slot>
    `}ready(){super.ready(),this.addEventListener("pointerdown",t=>{t.target===this&&t.preventDefault()}),this.addEventListener("click",t=>{t.target===this&&this.shadowRoot.querySelector("slot:not([name])").assignedNodes({flatten:!0}).forEach(e=>e.focus&&e.focus())})}};C(Br);var hn=v`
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
`;var cn=v`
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
`,un=v`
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
`;Me({name:"--_field-input-custom-height",syntax:"<length>",inherits:!1,initialValue:"0px"});var pn=v`
  :host::before {
    --_field-input-custom-height: var(--vaadin-input-field-height, 0px);
    --_field-input-height: max(var(--_field-input-custom-height), var(--_field-input-default-height));
  }
`;var fn=[cn,un,pn,hn];var oi=class extends K{constructor(t,e,i={}){let{uniqueIdPrefix:s}=i;super(t,"input","input",{initializer:(o,n)=>{n.value&&(o.value=n.value),n.type&&o.setAttribute("type",n.type),o.id=this.defaultId,typeof e=="function"&&e(o)},useUniqueId:!0,uniqueIdPrefix:s})}};var ul=r=>class extends r{static get properties(){return{inputElement:{type:Object,readOnly:!0,observer:"_inputElementChanged",sync:!0},type:{type:String,readOnly:!0},value:{type:String,value:"",observer:"_valueChanged",notify:!0,sync:!0}}}constructor(){super(),this._boundOnInput=this._onInput.bind(this),this._boundOnChange=this._onChange.bind(this)}get _hasValue(){return this.value!=null&&this.value!==""}get _inputElementValueProperty(){return"value"}get _inputElementValue(){return this.inputElement?this.inputElement[this._inputElementValueProperty]:void 0}set _inputElementValue(e){this.inputElement&&(this.inputElement[this._inputElementValueProperty]=e)}clear(){this.value="",this._inputElementValue=""}_addInputListeners(e){e.addEventListener("input",this._boundOnInput),e.addEventListener("change",this._boundOnChange)}_removeInputListeners(e){e.removeEventListener("input",this._boundOnInput),e.removeEventListener("change",this._boundOnChange)}_forwardInputValue(e){this.inputElement&&(this._inputElementValue=e??"")}_inputElementChanged(e,i){e?this._addInputListeners(e):i&&this._removeInputListeners(i)}_onInput(e){let i=e.composedPath()[0];this.__userInput=e.isTrusted,this.value=i.value,this.__userInput=!1}_onChange(e){}_toggleHasValue(e){this.toggleAttribute("has-value",e)}_valueChanged(e,i){this._toggleHasValue(this._hasValue),!(e===""&&i===void 0)&&(this.__userInput||this._forwardInputValue(e))}},ni=I(ul);var _n=r=>class extends ni(Fe(r)){static get properties(){return{clearButtonVisible:{type:Boolean,reflectToAttribute:!0,value:!1}}}get clearElement(){return console.warn(`Please implement the 'clearElement' property in <${this.localName}>`),null}ready(){super.ready(),this.clearElement&&(this.clearElement.addEventListener("mousedown",e=>this._onClearButtonMouseDown(e)),this.clearElement.addEventListener("click",e=>this._onClearButtonClick(e)))}_onClearButtonClick(e){e.preventDefault(),this._onClearAction()}_onClearButtonMouseDown(e){this._shouldKeepFocusOnClearMousedown()&&e.preventDefault(),Ae||this.inputElement.focus()}_onEscape(e){super._onEscape(e),this.clearButtonVisible&&this.value&&!this.readonly&&(e.stopPropagation(),this._onClearAction())}_onClearAction(){this._inputElementValue="",this.inputElement.dispatchEvent(new Event("input",{bubbles:!0,composed:!0})),this.inputElement.dispatchEvent(new Event("change",{bubbles:!0}))}_shouldKeepFocusOnClearMousedown(){return Pe(this.inputElement)}};var ai=class{#e;#t=!1;#i;#r;#o;#s;#n;#a=[];#d=[];constructor(t){this.host=t}setTarget(t){this.#e=t,this.#h(),this.#c(),this.#l(),this.#u()}setRequired(t){this.#t=t,this.#u()}setLabel(t){this.#i=t,this.#h()}setLabelledBy(t){this.#r=t,this.#c()}setDescribedBy(t){this.#o=t,this.#l()}setErrorId(t){this.#s=t,this.#l()}setHelperId(t){this.#n=t,this.#l()}#h(){this.#e&&z(this.#e,"aria-label",this.#i)}#c(){this.#e&&(sr(this.#e,"aria-labelledby",this.#a),this.#a=[this.#r],rr(this.#e,"aria-labelledby",this.#a))}#l(){this.#e&&(sr(this.#e,"aria-describedby",this.#d),this.#d=[this.#o,this.#n,this.#s],rr(this.#e,"aria-describedby",this.#d))}#u(){this.#e&&(["input","textarea"].includes(this.#e.localName)||z(this.#e,"aria-required",this.#t))}};var q=document.createElement("div");q.style.position="fixed";q.style.clip="rect(0px, 0px, 0px, 0px)";q.setAttribute("aria-live","polite");document.body.appendChild(q);var li;function mn(r,t={}){let e=t.mode||"polite",i=t.timeout??150;e==="alert"?(q.removeAttribute("aria-live"),q.removeAttribute("role"),li=g.debounce(li,B,()=>{q.setAttribute("role","alert")})):(li&&li.cancel(),q.removeAttribute("role"),q.setAttribute("aria-live",e)),q.textContent="",setTimeout(()=>{q.textContent=r},i)}var di=class extends j{constructor(t){super(t,"error-message","div")}setErrorMessage(t){this.errorMessage=t,this.updateDefaultNode(this.node)}setInvalid(t){this.invalid=t,this.updateDefaultNode(this.node)}initAddedNode(t){t!==this.defaultNode&&this.initCustomNode(t)}initNode(t){this.updateDefaultNode(t)}initCustomNode(t){t.textContent&&!this.errorMessage&&(this.errorMessage=t.textContent.trim()),super.initCustomNode(t)}restoreDefaultNode(){this.attachDefaultNode()}updateDefaultNode(t){let{errorMessage:e,invalid:i}=this,s=!!(i&&e&&e.trim()!=="");t&&(t.textContent=s?e:"",t.hidden=!s,s&&mn(e,{mode:"assertive"})),super.updateDefaultNode(t)}};var hi=class extends j{constructor(t){super(t,"helper",null)}setHelperText(t){this.helperText=t,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{helperText:t}=this;if(t&&t.trim()!==""){this.tagName="div";let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(t){t&&(t.textContent=this.helperText),super.updateDefaultNode(t)}initCustomNode(t){super.initCustomNode(t),this.observeNode(t)}};var ci=class extends j{constructor(t){super(t,"label","label")}setLabel(t){this.label=t,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{label:t}=this;if(t&&t.trim()!==""){let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(t){t&&(t.textContent=this.label),super.updateDefaultNode(t)}initCustomNode(t){super.initCustomNode(t),this.observeNode(t)}};var gn=r=>class extends r{static get properties(){return{label:{type:String,observer:"_labelChanged"}}}constructor(){super(),this._labelController=new ci(this),this._labelController.addEventListener("slot-content-changed",e=>{this.toggleAttribute("has-label",e.detail.hasContent)})}get _labelId(){return this._labelNode?.id}get _labelNode(){return this._labelController.node}ready(){super.ready(),this.addController(this._labelController)}_labelChanged(e){this._labelController.setLabel(e)}};var pl=r=>class extends r{static get properties(){return{invalid:{type:Boolean,reflectToAttribute:!0,notify:!0,value:!1,sync:!0},manualValidation:{type:Boolean,value:!1},required:{type:Boolean,reflectToAttribute:!0,sync:!0}}}validate(){let t=this.checkValidity();return this._setInvalid(!t),this.dispatchEvent(new CustomEvent("validated",{detail:{valid:t}})),t}checkValidity(){return!this.required||!!this.value}_setInvalid(t){this._shouldSetInvalid(t)&&(this.invalid=t)}_shouldSetInvalid(t){return!0}_requestValidation(){this.manualValidation||this.validate()}},ui=I(pl);var vn=r=>class extends ui(gn(r)){static get properties(){return{ariaTarget:{type:Object},errorMessage:{type:String},helperText:{type:String},accessibleName:{type:String},accessibleNameRef:{type:String},accessibleDescriptionRef:{type:String}}}constructor(){super(),this._labelController.addEventListener("slot-content-changed",e=>{this.#e(e)}),this._helperController=new hi(this),this._helperController.addEventListener("slot-content-changed",e=>{this.#t(e)}),this._errorController=new di(this),this._errorController.addEventListener("slot-content-changed",e=>{this.#i(e)}),this._fieldAriaController=new ai(this)}get _errorNode(){return this._errorController.node}get _helperNode(){return this._helperController.node}ready(){super.ready(),this.addController(this._fieldAriaController),this.addController(this._helperController),this.addController(this._errorController)}updated(e){super.updated(e),e.has("invalid")&&this._errorController.setInvalid(this.invalid),e.has("errorMessage")&&this._errorController.setErrorMessage(this.errorMessage),e.has("helperText")&&this._helperController.setHelperText(this.helperText),e.has("ariaTarget")&&this._fieldAriaController.setTarget(this.ariaTarget),e.has("required")&&this._fieldAriaController.setRequired(this.required),e.has("accessibleName")&&this.__updateFieldAriaControllerLabel(),(e.has("accessibleName")||e.has("accessibleNameRef"))&&this.__updateFieldAriaControllerLabelledBy(),e.has("accessibleDescriptionRef")&&this.__updateFieldAriaControllerDescribedBy()}__updateFieldAriaControllerLabel(){this._fieldAriaController.setLabel(this.accessibleName)}__updateFieldAriaControllerLabelledBy(){let e=null;this.accessibleNameRef?e=this.accessibleNameRef:this.hasAttribute("has-label")&&!this.accessibleName&&(e=this._labelNode?.id),this._fieldAriaController.setLabelledBy(e)}__updateFieldAriaControllerDescribedBy(){this._fieldAriaController.setDescribedBy(this.accessibleDescriptionRef)}#e(e){this.__updateFieldAriaControllerLabelledBy()}#t(e){let{hasContent:i}=e.detail;this.toggleAttribute("has-helper",i),i?this._fieldAriaController.setHelperId(this._helperNode?.id):this._fieldAriaController.setHelperId(null)}#i(e){this.toggleAttribute("has-error-message",e.detail.hasContent),setTimeout(()=>{this.invalid?this._fieldAriaController.setErrorId(this._errorNode?.id):this._fieldAriaController.setErrorId(null)})}};var fl=r=>class extends Vt(ui(ni(r))){static get constraints(){return["required"]}static get delegateAttrs(){return[...super.delegateAttrs,"required"]}ready(){super.ready(),this._createConstraintsObserver()}checkValidity(){return this.inputElement&&this._hasValidConstraints(this.constructor.constraints.map(e=>this[e]))?this.inputElement.checkValidity():!this.invalid}_hasValidConstraints(e){return e.some(i=>this.__isValidConstraint(i))}_createConstraintsObserver(){this._createMethodObserver(`_constraintsChanged(stateTarget, ${this.constructor.constraints.join(", ")})`)}_constraintsChanged(e,...i){if(!e)return;let s=this._hasValidConstraints(i),o=this.__previousHasConstraints&&!s;(this._hasValue||this.invalid)&&s?this._requestValidation():o&&!this.manualValidation&&this._setInvalid(!1),this.__previousHasConstraints=s}_onChange(e){e.stopPropagation(),this._requestValidation(),this.dispatchEvent(new CustomEvent("change",{detail:{sourceEvent:e},bubbles:e.bubbles,cancelable:e.cancelable}))}__isValidConstraint(e){return!!e||e===0}},bn=I(fl);var yn=r=>class extends si(Ht(bn(vn(_n(Fe(r)))))){static get properties(){return{allowedCharPattern:{type:String,observer:"_allowedCharPatternChanged"},autoselect:{type:Boolean,value:!1},name:{type:String,reflectToAttribute:!0},placeholder:{type:String,reflectToAttribute:!0},readonly:{type:Boolean,value:!1,reflectToAttribute:!0},title:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"name","type","placeholder","readonly","invalid","title"]}constructor(){super(),this._boundOnPaste=this._onPaste.bind(this),this._boundOnDrop=this._onDrop.bind(this),this._boundOnBeforeInput=this._onBeforeInput.bind(this)}get slotStyles(){let e=this.localName;return[`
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
        `]}_onFocus(e){super._onFocus(e),this.autoselect&&this.inputElement&&this.inputElement.select()}_addInputListeners(e){super._addInputListeners(e),e.addEventListener("paste",this._boundOnPaste),e.addEventListener("drop",this._boundOnDrop),e.addEventListener("beforeinput",this._boundOnBeforeInput)}_removeInputListeners(e){super._removeInputListeners(e),e.removeEventListener("paste",this._boundOnPaste),e.removeEventListener("drop",this._boundOnDrop),e.removeEventListener("beforeinput",this._boundOnBeforeInput)}_onKeyDown(e){super._onKeyDown(e),this.allowedCharPattern&&!this.__shouldAcceptKey(e)&&e.target===this.inputElement&&(e.preventDefault(),this._markInputPrevented())}_markInputPrevented(){this.setAttribute("input-prevented",""),this._preventInputDebouncer=g.debounce(this._preventInputDebouncer,L.after(200),()=>{this.removeAttribute("input-prevented")})}_shouldAcceptText(e){return this.__allowedTextRegExp.test(e)}__shouldAcceptKey(e){return e.metaKey||e.ctrlKey||!e.key||e.key.length!==1||this.__allowedCharRegExp.test(e.key)}_onPaste(e){if(this.allowedCharPattern){let i=e.clipboardData.getData("text");this._shouldAcceptText(i)||(e.preventDefault(),this._markInputPrevented())}}_onDrop(e){if(this.allowedCharPattern){let i=e.dataTransfer.getData("text");this._shouldAcceptText(i)||(e.preventDefault(),this._markInputPrevented())}}_onBeforeInput(e){this.allowedCharPattern&&e.data&&!this._shouldAcceptText(e.data)&&(e.preventDefault(),this._markInputPrevented())}_allowedCharPatternChanged(e){if(e)try{this.__allowedCharRegExp=new RegExp(`^${e}$`,"u"),this.__allowedTextRegExp=new RegExp(`^${e}*$`,"u")}catch(i){console.error(i)}}};var xn=r=>class extends yn(r){static get properties(){return{autocomplete:{type:String},autocorrect:{type:String,reflectToAttribute:!0},autocapitalize:{type:String,reflectToAttribute:!0}}}static get delegateAttrs(){return[...super.delegateAttrs,"autocapitalize","autocomplete","autocorrect"]}_inputElementChanged(e,i){super._inputElementChanged(e,i),e&&(e.value&&e.value!==this.value&&(console.warn(`Please define value on the <${this.localName}> component!`),e.value=""),this.value&&(e.value=this.value))}_setFocused(e){super._setFocused(e),!e&&document.hasFocus()&&this._requestValidation()}_onInput(e){super._onInput(e),this.invalid&&this._requestValidation()}_valueChanged(e,i){super._valueChanged(e,i),i!==void 0&&this.invalid&&this._requestValidation()}};var pi=class{constructor(t,e){this.input=t,e.addEventListener("slot-content-changed",i=>{this.#e(i.detail.node)}),this.#e(e.node)}#e(t){t&&(t.addEventListener("click",this.#t),this.input&&t.setAttribute("for",this.input.id))}#t=()=>{let t=e=>{e.stopImmediatePropagation(),this.input.removeEventListener("click",t)};this.input.addEventListener("click",t)}};var wn=r=>class extends xn(r){static get properties(){return{maxlength:{type:Number},minlength:{type:Number},pattern:{type:String},inputMode:{type:String,attribute:"inputmode"}}}static get delegateAttrs(){return[...super.delegateAttrs,"maxlength","minlength","pattern","inputMode"]}static get constraints(){return[...super.constraints,"maxlength","minlength","pattern"]}constructor(){super(),this._setType("text")}get clearElement(){return this.$.clearButton}ready(){super.ready(),this.addController(new oi(this,e=>{this._setInputElement(e),this._setFocusElement(e),this.stateTarget=e,this.ariaTarget=e})),this.addController(new pi(this.inputElement,this._labelController))}};var Hr=class extends wn(T(P(S(E(y))))){static get is(){return"vaadin-text-field"}static get styles(){return[fn]}render(){return m`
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
    `}ready(){super.ready(),this._tooltipController=new O(this),this._tooltipController.setPosition("top"),this._tooltipController.setAriaTarget(this.inputElement),this.addController(this._tooltipController)}_renderSuffix(){return m`
      <slot name="suffix" slot="suffix"></slot>
      <div id="clearButton" part="field-button clear-button" slot="suffix" aria-hidden="true"></div>
    `}};C(Hr);var Cn=document.createElement("template");Cn.innerHTML='<svg><defs><g id="vaadin:angle-down"><path d="M13 4v2l-5 5-5-5v-2l5 5z"></path></g><g id="vaadin:angle-up"><path d="M3 12v-2l5-5 5 5v2l-5-5z"></path></g><g id="vaadin:arrow-left"><path d="M7.4 12.5l-3.6-3.5h12.2v-2h-12.2l3.6-3.5-1.5-1.4-5.9 5.9 5.9 5.9z"></path></g><g id="vaadin:copy-o"><path d="M13 3h-3l-3-3h-7v13h6v3h10v-10l-3-3zM7 1l2 2h-2v-2zM1 12v-11h5v3h3v8h-8zM15 15h-8v-2h3v-9h2v3h3v8zM13 6v-2l2 2h-2z"></path></g><g id="vaadin:folder-open-o"><path d="M14 6v-2h-7l-1-2h-4l-1 2h-1v11h14l2-9h-2zM14.9 7l-1.6 7-11.9-0.1 2.3-6.9h11.2zM1 5h0.6l1-2h2.6l1.2 2h6.6v1h-10l-2 5.9v-6.9z"></path></g><g id="vaadin:lightbulb"><path d="M8 0c-2.761 0-5 2.239-5 5 0.013 1.672 0.878 3.138 2.182 3.989l0.818 2.011c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5c-0.276 0-0.5 0.224-0.5 0.5s0.224 0.5 0.5 0.5h0.41c0.342 0.55 0.915 0.929 1.581 0.999 0.684-0.071 1.258-0.449 1.594-0.99l0.415-0.009c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5c0.276 0 0.5-0.224 0.5-0.5s-0.224-0.5-0.5-0.5l0.8-2c1.322-0.862 2.187-2.328 2.2-3.998 0-2.763-2.239-5.002-5-5.002zM10.25 8.21l-0.25 0.17-0.11 0.29-0.89 2.14c-0.042 0.111-0.147 0.189-0.27 0.19h-1.51c-0.103-0.020-0.186-0.093-0.219-0.188l-0.871-2.142-0.13-0.29-0.25-0.18c-1.045-0.7-1.729-1.868-1.75-3.197-0-2.212 1.791-4.003 4-4.003s4 1.791 4 4c-0.017 1.336-0.702 2.509-1.736 3.201z"></path><path d="M10.29 3c-0.574-0.612-1.387-0.995-2.289-1l-0.001 1c0.585 0.002 1.115 0.238 1.5 0.62 0.278 0.386 0.459 0.858 0.499 1.37l1.001 0.009c-0.045-0.756-0.305-1.443-0.718-2.011z"></path></g><g id="vaadin:play"><path d="M2 1v14l12-7z"></path></g><g id="vaadin:search"><path d="M15.7 14.3l-4.2-4.2c-0.2-0.2-0.5-0.3-0.8-0.3 0.8-1 1.3-2.4 1.3-3.8 0-3.3-2.7-6-6-6s-6 2.7-6 6 2.7 6 6 6c1.4 0 2.8-0.5 3.8-1.4 0 0.3 0 0.6 0.3 0.8l4.2 4.2c0.2 0.2 0.5 0.3 0.7 0.3s0.5-0.1 0.7-0.3c0.4-0.3 0.4-0.9 0-1.3zM6 10.5c-2.5 0-4.5-2-4.5-4.5s2-4.5 4.5-4.5 4.5 2 4.5 4.5-2 4.5-4.5 4.5z"></path></g></defs></svg>';ft.register("vaadin",16,Cn);})();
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

@vaadin/component-base/src/tooltip-controller.js:
@vaadin/component-base/src/slot-child-observe-controller.js:
@vaadin/a11y-base/src/announce.js:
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
*/
