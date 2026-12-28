# Kaam: Crystal Valley game me High Graphics mode upgrade karo

Main tumhe apni game ki HTML file de raha hoon. Ye Three.js (file ke andar hi hai) se bani 3D game hai. Isme "Graphics: High / Low" button pehle se hai. Uniform `hq` High me 1 aur Low me 0 hota hai.

## Kya add karna hai (sirf High mode me)
1. Zameen par chalte hue badalon ki chhaya
2. Ghaas me rang ka farak, chhaya aur dhoop ke saamne chamak
3. Paani me baareek lehren aur sun sparkle
4. Sun rays, tez gaadi par kinaron ka blur, color grading aur vignette
5. Real pine trees: layers, pattedaar kinare, bark, moss aur hawa se hilna

## Niyam
- Neeche 11 changes hain. Inhe isi order me lagao.
- Har change me FIND wala text file me dhundo aur use REPLACE wale text se badlo. FIND ek lambi line ka chhota hissa bhi ho sakta hai, to baaki line waisi hi rakho.
- Code ko bilkul waisa hi copy karo. Chhota, saaf ya dobara likhne ki koshish mat karo.
- Three.js library aur baaki game code ko mat chhedo. Three.js ko update bhi mat karo.
- Poori file dobara likhne ke bajay sirf ye edits karo. Koi FIND text na mile to andaza mat lagao, mujhe batao.
- Ant me check karo ki High aur Low dono mode bina shader error ke chalte hain.

## Change 1: Cloud shadow function

FIND:
```js
vec3 bumpN(vec3 n,vec4 t,float s){
```

REPLACE:
```js
float cloudShade(vec3 p){vec2 q=p.xz*.018+vec2(time*.09,time*.04);float f=vn(vec3(q,0.))*.65+vn(vec3(q*2.7,3.))*.35;return 1.-.6*smoothstep(.48,.72,f);}
vec3 bumpN(vec3 n,vec4 t,float s){
```

## Change 2: Cloud shadow ko lighting me lagana

FIND:
```js
*sunC*nl*shadow(p+n*.2)+
```

REPLACE:
```js
*sunC*nl*shadow(p+n*.2)*cloudShade(p)+
```

## Change 3: Ghaas (grass) shader

FIND:
```js
void main(){gl_FragColor=vec4(haze(light(mix(vec3(.12,.28,.05),vec3(.6,.7,.2),k),vec3(0,1,0)),w),1.);}
```

REPLACE:
```js
void main(){vec3 g=mix(vec3(.12,.28,.05),vec3(.6,.7,.2),k);g=mix(g,g*vec3(1.35,1.05,.6),smoothstep(.35,.75,vn(w*.08)));vec3 v=normalize(w-cameraPosition);float lit=shadow(w+vec3(0,.3,0))*cloudShade(w);vec3 c=light(g,vec3(0,1,0))*(.55+.45*lit)*(.65+.45*k);c+=vec3(.75,.85,.2)*pow(max(dot(v,sun),0.),4.)*k*k*lit*.7;gl_FragColor=vec4(haze(c,w),1.);}
```

## Change 4: Paani ki lehren

FIND:
```js
vec3 v=normalize(cameraPosition-w);float f=.04+
```

REPLACE:
```js
if(hq>.5){m.xz+=(vec2(vn(vec3(q*2.3+time*.6,time)),vn(vec3(q*2.3-time*.5,time+5.)))-.5)*.55;m=normalize(m);}
vec3 v=normalize(cameraPosition-w);float f=.04+
```

## Change 5: Paani ki chamak

FIND:
```js
c=reflectMix(c,w,m,1.8);
```

REPLACE:
```js
c=reflectMix(c,w,m,1.8);if(hq>.5){c+=vec3(.02,.16,.13)*pow(max(dot(v,vec3(0,1,0)),0.),2.);float g=pow(max(dot(reflect(-v,m),sun),0.),40.);c+=vec3(1.,.8,.45)*g*step(.82,vn(vec3(q*7.,time*5.)))*5.;}
```

## Change 6: Sun rays, speed blur, color grading

FIND:
```js
const comp=fx('uniform sampler2D g,h;void main(){gl_FragColor=vec4(texture2D(t,v).rgb+texture2D(g,v).rgb*.55+texture2D(h,v).rgb*.6,1.);}',{t:{value:null},g:{value:null},h:{value:null},d:{value:new T.Vector2()}});
```

REPLACE:
```js
const comp=fx(`uniform sampler2D g,h;uniform vec2 sunP;uniform float ray,rush,asp;
void main(){vec2 c=v-.5;vec3 col=texture2D(t,v).rgb;
if(rush>.001){float e=rush*smoothstep(.15,.7,length(c));vec3 s=col;for(int i=1;i<8;i++)s+=texture2D(t,v-c*e*float(i)/7.).rgb;col=s/8.;}
col+=texture2D(g,v).rgb*.6+texture2D(h,v).rgb*.7;
if(ray>.001){vec3 s=vec3(0);float fall=1.,j=fract(sin(dot(v,vec2(12.9898,78.233)))*43758.5453);
for(int i=0;i<40;i++){vec2 p=v+(sunP-v)*(float(i)+j)/40.;s+=texture2D(h,p).rgb*smoothstep(.3,0.,length((p-sunP)*vec2(asp,1.)))*fall;fall*=.97;}
col+=s*vec3(1.,.78,.48)*ray*.22;}
float l=dot(col,vec3(.299,.587,.114));col=mix(vec3(l),col,1.14);
col=mix(col,col*col*(3.-2.*col),.22);
col*=mix(vec3(.94,.98,1.07),vec3(1.05,1.,.94),smoothstep(.15,.75,l));
col*=1.-.38*smoothstep(.35,.85,length(c));
gl_FragColor=vec4(col,1.);}`,{t:{value:null},g:{value:null},h:{value:null},d:{value:new T.Vector2()},sunP:{value:new T.Vector2()},ray:{value:0},rush:{value:0},asp:{value:1}});
```

## Change 7: Sun rays ki settings har frame

FIND:
```js
comp.uniforms.h.value=rtD.texture;
```

REPLACE:
```js
comp.uniforms.h.value=rtD.texture;const u=comp.uniforms,q=U.sun.value.clone().multiplyScalar(800).add(cam.position).project(cam),ahead=cam.getWorldDirection(V(0,0,0)).dot(U.sun.value);
u.sunP.value.set(q.x*.5+.5,q.y*.5+.5);u.ray.value=T.MathUtils.smoothstep(ahead,.2,.7);u.asp.value=W/h;u.rush.value=vehicle?.09*T.MathUtils.smoothstep(Math.abs(spd),16,55):0;
```

## Change 8: Shader function declaration

FIND:
```js
float hash(vec3 p);float vn(vec3 p);

```

REPLACE:
```js
float hash(vec3 p);float vn(vec3 p);float cloudShade(vec3 p);

```

## Change 9: Pedon ke shaders aur nayi pine shape

FIND:
```js
inst(new T.CylinderGeometry(.25,.4,3,6).translate(0,1.5,0),solid('.25,.15,.08')
```

REPLACE:
```js
const treeVert=`varying vec3 w,n,o;varying float e;void main(){vec4 q=vec4(position,1.);vec3 m=normal;o=position;e=1.-uv.y;
#ifdef USE_INSTANCING
q=instanceMatrix*q;m=mat3(instanceMatrix)*m;
#endif
vec4 W=modelMatrix*q;if(hq>.5){float h=max(position.y-2.,0.)/6.;W.xz+=vec2(.16,.09)*sin(time*1.5+W.x*.3+W.z*.2)*h*h;}w=W.xyz;n=normalize(mat3(modelMatrix)*m);gl_Position=projectionMatrix*viewMatrix*W;}`;
const bark=mat(treeVert,`varying vec3 w,n,o;void main(){vec3 c=vec3(.25,.15,.08),m=normalize(n);if(hq>.5){float a=atan(o.z,o.x),g=vn(vec3(a*7.,o.y*1.6,0.)),f=vn(w*9.);c*=.45+.9*g+.3*f;c=mix(c,vec3(.16,.22,.07),smoothstep(.55,.8,vn(w*2.))*.6);m=normalize(m+vec3(-m.z,0.,m.x)*(g-.5)*1.4);c*=mix(1.,.45,smoothstep(1.4,3.,o.y));}gl_FragColor=vec4(haze(pbr(c,m,.9,0.,w),w),1.);}`);
const leaves=mat(treeVert,`varying vec3 w,n,o;varying float e;void main(){vec3 m=normalize(n);if(hq<.5){gl_FragColor=vec4(haze(pbr(vec3(.06,.23,.12),m,.75,0.,w),w),1.);return;}
float a=atan(o.z,o.x),needle=vn(vec3(a*22.,o.y*5.,length(o.xz)*3.)),clump=vn(o*3.5);if(e>.62&&needle*.6+clump*.4<(e-.62)*1.7)discard;
if(!gl_FrontFacing)m=-m;m=normalize(m+(vec3(vn(w*5.),vn(w*5.+7.),vn(w*5.+13.))-.5)*1.3);
vec3 c=mix(vec3(.03,.14,.08),vec3(.17,.34,.1),clump*.6+needle*.4);c=mix(c,c*vec3(1.5,1.15,.7),smoothstep(.45,.8,vn(w*.11)));
float ao=mix(.4,1.15,smoothstep(.1,.95,e))*(.75+.25*smoothstep(2.,7.,o.y));vec3 col=pbr(c*ao,m,.85,0.,w);
float back=pow(max(dot(normalize(w-cameraPosition),sun),0.),3.);col+=vec3(.45,.55,.12)*back*e*e*shadow(w+sun*.6)*cloudShade(w)*.6;
gl_FragColor=vec4(haze(col,w),1.);}`,{side:T.DoubleSide});
const pineLow=new T.ConeGeometry(2,6,8).translate(0,5,0),pineHigh=(()=>{const P=[],N=[],U2=[];[[2.5,2.6,3.2],[2.15,2.4,4.2],[1.75,2.3,5.2],[1.35,2.1,6.2],[.9,1.9,7.15]].forEach(([r,h,y],t)=>{const c=new T.ConeGeometry(r,h,18,3,true),a=c.attributes.position,uv=c.attributes.uv;
for(let i=0;i<a.count;i++){const x=a.getX(i),z=a.getZ(i),d=1-uv.getY(i),k=Math.round((Math.atan2(z,x)/6.2832+.5)*18)%18,j=k%2?1-.22*d:1+.08*d;a.setXYZ(i,x*j,a.getY(i)-(k%2?0:.25*d*d),z*j)}
c.rotateY(t*.7);c.translate(0,y,0);const g=c.toNonIndexed();P.push(...g.attributes.position.array);N.push(...g.attributes.normal.array);U2.push(...g.attributes.uv.array)});
const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(P,3));g.setAttribute('normal',new T.Float32BufferAttribute(N,3));g.setAttribute('uv',new T.Float32BufferAttribute(U2,2));return g})();
inst(new T.CylinderGeometry(.25,.4,3,10).translate(0,1.5,0),bark
```

## Change 10: Pine leaves lagana

FIND:
```js
k=0;inst(new T.ConeGeometry(2,6,8).translate(0,5,0),solid('.06,.23,.12'),trees,()=>O.scale.setScalar(sizes[k++]));
```

REPLACE:
```js
k=0;inst(pineLow,leaves,trees,()=>O.scale.setScalar(sizes[k++]));const pines=scat[scat.length-1].M;
```

## Change 11: High/Low par ped ki shape badalna

FIND:
```js
grass.forEach(c=>c.M.visible=on);
```

REPLACE:
```js
grass.forEach(c=>c.M.visible=on);pines.geometry=on?pineHigh:pineLow;
```
