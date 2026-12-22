// एक ही जगह से दोनों बनते हैं: architecture.drawio और index.html के अंदर के SVG
import fs from 'node:fs'; import zlib from 'node:zlib';
const dir=import.meta.dirname, out=dir+'/..';
const n=(id,x,y,w,h,kind,title,sub=[])=>({id,x,y,w,h,kind,title,sub});
// E('java r =155','llm l =155','label',[बीच के points],{dash}) ; =N पक्की जगह, N बीच से दूरी
const E=(a,b,label='',via=[],o={})=>({a,b,label,via,...o});
const D=[
{key:'E2E',name:'0 End-to-end flow',W:1180,H:614,alt:'Dealer को error आता है, bot fix देता है; हल न हो तो ticket team को जाता है और team का नया fix वापस bot में जुड़ता है',nodes:[
 n('z1',12,8,1156,170,'lane','Dealer'),n('z2',12,222,1156,170,'lane','हमारा system'),n('z3',12,436,1156,170,'lane','हमारी team (dealer को नहीं दिखेगा)'),
 n('a1',30,55,200,105,'person','1. Error आया',['"Record not found"']),n('a2',260,55,200,105,'person','2. Help link दबाया',['screen के कोने में']),
 n('a3',720,55,200,105,'good','5. एक-एक step',['हर step पर पूछेगा:','ठीक हुआ?']),n('a5',950,55,200,105,'good','6. काम हो गया',['Ticket बना ही नहीं']),
 n('ai',30,269,200,105,'py','AI model',['बात समझना,','आसान भाषा में बताना']),n('b1',260,269,200,105,'java','3. Chat खुला',['Screen ID अपने आप','साथ आई']),
 n('b2',490,269,200,105,'java','4. Search',['approved fixes, FAQ,','पुराने tickets']),n('b4',720,269,200,105,'java','Fix मिला?',['Confidence की','तीन जाँच']),n('b5',950,269,200,105,'warn','7. Ticket draft',['सारी जानकारी','पहले से भरी हुई']),
 n('c5',260,483,200,105,'plain','Dashboard',['किस type के','कितने incidents']),n('c3',490,483,200,105,'person','10. Approve',['जानकार व्यक्ति','जाँचता है']),n('c2',720,483,200,105,'person','9. नया fix लिखा',['error, कारण, steps']),n('c1',950,483,200,105,'person','8. Team ने हल ढूँढा',['ticket पढ़कर'])],
 edges:[E('a1 r','a2 l'),E('a2 b','b1 t'),E('ai r -15','b1 l -15'),E('b1 l 15','ai r 15'),E('b1 r','b2 l'),E('b2 r','b4 l'),E('b4 t','a3 b','हाँ'),E('a3 r','a5 l'),E('b4 r','b5 l','ना'),
 E('a3 b 60','b5 t','ठीक नहीं हुआ',[[880,205],[1050,205]]),E('b5 b','c1 t'),E('c1 l','c2 r'),E('c2 l','c3 r'),E('c3 t','b2 b','bot ने सीखा'),E('b1 b','c5 t','गिनती')]},

{key:'OVER',name:'1 Overview',W:1000,H:430,alt:'User chat screen से Java app तक जाता है, जो database और AI model की मदद से जवाब देता है',nodes:[
 n('u',12,160,180,100,'person','User',['टूटी-फूटी English','में problem लिखता है']),
 n('s',272,160,180,100,'plain','Chat screen',['Browser में']),
 n('j',532,140,200,140,'java','Java app',['सवाल पूछता है','fix ढूँढता है','step-by-step बताता है']),
 n('d',812,20,176,100,'db','Database',['tickets, FAQ, fixes']),
 n('a',812,160,176,100,'py','AI model',['समझना और','समझाना']),
 n('t',812,310,176,100,'warn','Support team',['हल न हो तो','तैयार ticket']),
 n('x',532,340,200,76,'person','जानकार व्यक्ति',['Fix approve करता है'])],
 edges:[E('u r -18','s l -18','सवाल'),E('s l 18','u r 18','जवाब'),E('s r -18','j l -18'),E('j l 18','s r 18'),
 E('j r =165','d l','',[[772,165],[772,70]]),E('j r','a l'),E('j r =255','t l','',[[772,255],[772,360]]),E('x t','j b')]},

{key:'HLD',name:'2 HLD',W:1180,H:850,alt:'High level design: Nginx, Java app के दस हिस्से, Ollama, PostgreSQL, और बाद में Redis',nodes:[
 n('zone',230,8,938,830,'zone','अपना network: ticket का text यहाँ से बाहर नहीं जाता'),
 n('br',12,120,170,90,'person','Browser',['React chat screen']),
 n('ad',12,330,170,90,'person','Admin',['fix approve, import']),
 n('sso',12,545,170,90,'plain','Company login',['SSO (OIDC)']),
 n('ng',262,120,130,300,'plain','Nginx',['HTTPS','Screen की','files']),
 n('java',440,50,425,580,'group','Java app (Spring Boot)'),
 n('api',452,96,195,90,'java','Chat API',['REST + live जवाब']),
 n('sec',658,96,195,90,'java','Security',['login, role, limit']),
 n('cv',452,202,195,90,'java','Conversation',['अगला सवाल क्या है']),
 n('cl',658,202,195,90,'java','Text सफ़ाई',['masking, glossary']),
 n('se',452,308,195,90,'java','Search',['code, शब्द, मतलब']),
 n('co',658,308,195,90,'java','Confidence',['High / Medium / Low']),
 n('wr',452,414,195,90,'java','Answer writer',['AI से समझाना']),
 n('ti',658,414,195,90,'java','Ticket draft',['हल न निकले तो']),
 n('im',452,520,195,90,'java','Import + admin',['CSV से tables']),
 n('hi',658,520,195,90,'java','History',['recent, feedback']),
 n('ol',935,50,215,330,'group','Ollama (AI server)'),
 n('ll',950,96,185,125,'py','Chat model',['7-8B size का','open model']),
 n('em',950,240,185,125,'py','Embedding model',['text को','768 numbers में']),
 n('mo',935,430,215,100,'later','Monitoring',['Actuator, Prometheus,','Grafana']),
 n('pg',440,705,425,115,'db','PostgreSQL',['pgvector: मतलब वाली search','pg_trgm: typo वाली search']),
 n('re',935,705,215,115,'later','Redis (बाद में)',['cache, rate limit','जब app की 2+ copy हों']),
 n('ba',262,705,130,115,'plain','Backup',['रोज़ रात को'])],
 edges:[E('br r','ng l =165'),E('ad r','ng l =375'),E('ng r','java l =270'),E('java l =590','sso r'),
 E('java r =155','ol l =155','prompt'),E('java r =300','ol l =300','text'),E('java r =480','mo l','गिनती'),E('java b','pg t','SQL'),
 E('java b =820','re t','cache',[[820,665],[1042.5,665]],{dash:1}),E('pg l','ba r')]},

{key:'MSG',name:'3 एक message का सफ़र',W:970,H:500,alt:'Message आने से जवाब दिखने तक के नौ कदम',nodes:[
 n('a',12,20,205,120,'person','1. User ने लिखा',['"irn not genrate"']),
 n('b',258,20,205,120,'java','2. जाँच + छिपाना',['Login सही है?','GSTIN, phone छिपाए']),
 n('c',504,20,205,120,'java','3. शब्द समझे',['bill = invoice','nil = zero']),
 n('d',750,20,205,120,'py','4. AI ने छाँटा',['screen? काम?','error code?']),
 n('e',750,190,205,120,'java','5. कुछ कमी है?',['Java के नियम','तय करते हैं']),
 n('f',504,190,205,120,'db','6. Search',['error code, FAQ,','पुराने tickets']),
 n('g',258,190,205,120,'java','7. Confidence',['तीन जाँच में से','कितनी पास']),
 n('h',12,190,205,120,'py','8. AI ने समझाया',['approved step को','आसान English में']),
 n('q',750,360,205,120,'warn','कमी है: सवाल पूछो',['"Which screen','are you on?"']),
 n('l',258,360,205,120,'warn','Low: fix मत दो',['सही type पूछो या','ticket draft दो']),
 n('z',12,360,205,120,'good','9. Screen पर जवाब',['Step + buttons','+ मिलते tickets'])],
 edges:[E('a r','b l'),E('b r','c l'),E('c r','d l'),E('d b','e t'),E('e l','f r'),E('f l','g r'),E('g l','h r'),E('e b','q t'),E('g b','l t'),E('h b','z t'),E('l l','z r')]},

{key:'STATE',name:'4 बातचीत की हालत',W:1000,H:370,alt:'बातचीत NEW से COLLECTING, GUIDING और फिर RESOLVED या ESCALATED तक जाती है',nodes:[
 n('n',12,140,170,100,'person','NEW',['बात शुरू हुई']),n('c',282,140,200,100,'java','COLLECTING',['screen, काम, error','पूछ रहा है']),
 n('g',582,140,190,100,'java','GUIDING',['एक-एक step','करवा रहा है']),n('r',820,20,168,100,'good','RESOLVED',['ठीक हो गया']),n('x',820,260,168,100,'warn','ESCALATED',['Ticket draft तैयार'])],
 edges:[E('n r','c l','problem'),E('c r','g l','fix मिला'),E('c t -40','c t 40','एक और सवाल',[[342,90],[422,90]]),E('g t -40','g t 40','अगला step',[[637,90],[717,90]]),
 E('g r -20','r l','',[[796,170],[796,70]]),E('g r 20','x l =290','',[[796,210],[796,290]]),E('c b','x l =330','3 सवाल के बाद भी पता नहीं',[[382,330]])]},

{key:'CONF',name:'5 Confidence',W:960,H:400,alt:'तीन जाँचों में से पास की गिनती से High, Medium या Low तय होता है',nodes:[
 n('a',12,20,330,100,'java','जाँच 1: मिलता ticket है?',['सबसे ऊपर वाले का score सीमा से ऊपर']),
 n('b',12,150,330,100,'java','जाँच 2: सब सहमत हैं?',['5 में से 3+ tickets एक ही type के']),
 n('c',12,280,330,100,'java','जाँच 3: सही fix पक्का है?',['Screen या error code का approved fix']),
 n('m',430,140,150,120,'plain','कितनी जाँच',['पास हुईं?']),
 n('h',690,20,260,100,'good','3 पास: High',['Step-by-step शुरू करो']),
 n('d',690,150,260,100,'plain','2 पास: Medium',['Step दो, पहले पक्का करवाओ']),
 n('l',690,280,260,100,'warn','0 या 1 पास: Low',['Fix नहीं, सवाल या ticket'])],
 edges:[E('a r','m l =164','',[[386,70],[386,164]]),E('b r','m l'),E('c r','m l =236','',[[386,330],[386,236]]),E('m r =164','h l','',[[635,164],[635,70]]),E('m r','d l'),E('m r =236','l l','',[[635,236],[635,330]])]},

{key:'PIPE',name:'6 Data की तैयारी',W:1000,H:400,alt:'Incidents, FAQ और screens की list जाँच और masking के बाद database में जाती है',nodes:[
 n('i',12,20,200,100,'plain','पुराने incidents',['CSV: title, type,','status, date']),n('f',12,150,200,100,'plain','FAQ sheet',['CSV: सवाल,','problem का ब्योरा']),n('s',12,280,200,100,'plain','Screens + errors',['ID, menu path,','error code']),
 n('c',290,150,190,100,'java','जाँच + masking',['duplicate, खाली,','personal data']),
 n('r',560,20,190,100,'person','जानकार व्यक्ति',['fix और FAQ जाँचकर','approve करता है']),
 n('e',560,280,190,100,'py','Embedding model',['हर text के','768 numbers']),
 n('d',820,150,168,100,'db','PostgreSQL',['search के','लिए तैयार'])],
 edges:[E('i r','c l =175','',[[250,70],[250,175]]),E('f r','c l'),E('s r','c l =225','',[[250,330],[250,225]]),E('c r','d l','tickets, screens'),E('c t','r l','fix, FAQ के drafts',[[385,70]]),E('r r','d t','approved',[[904,70]]),
 E('d b','e r =315','text',[[904,315]]),E('e r =350','d b 40','vector',[[944,350]])]},

{key:'ER',name:'7 Database',W:1170,H:790,alt:'ग्यारह tables और उनके रिश्ते',tables:[
 ['tickets',12,20,245,['id  PK','ticket_no  (unique)','category_id  FK','title','description','clean_text','status','resolution_notes','created_at','resolved_at','source','embedding  vector(768)']],
 ['glossary',12,460,245,['id  PK','word','meaning']],
 ['categories',312,20,245,['id  PK','code','name','owning_team']],
 ['faqs',312,210,245,['id  PK','category_id  FK','question','answer','status','audience','embedding  vector(768)']],
 ['conversations',312,450,245,['id  PK','user_ref','state','category_id  FK','screen_id  FK','action','error_code','fix_id  FK','current_step','confidence','created_at']],
 ['fixes',612,20,245,['id  PK','category_id  FK','likely_cause','checklist  JSON','status','approved_by','approved_at','version','audience']],
 ['fix_steps',612,316,245,['id  PK','fix_id  FK','step_no','instruction','expected_result']],
 ['messages',612,530,245,['id  PK','conversation_id  FK','role','masked_text','matches  JSON','model_version','created_at']],
 ['known_errors',912,20,245,['id  PK','screen_id  FK','fix_id  FK','error_code','error_text']],
 ['screens',912,250,245,['id  PK','screen_code','name','menu_path']],
 ['feedback',912,530,245,['id  PK','conversation_id  FK','is_correct','correct_category_id  FK','comment']]],
 edges:[{pts:[[312,88],[257,88]],label:'1:कई'},{pts:[[557,88],[612,88]],label:'1:कई'},{pts:[[857,88],[912,88]],label:'1:कई'},{pts:[[434,156],[434,210]],label:'1:कई'},{pts:[[734,281],[734,316]],label:'1:कई'},{pts:[[1034,250],[1034,181]],label:'1:कई'},{pts:[[557,600],[612,600]],label:'1:कई'},{pts:[[557,745],[584,745],[584,770],[1034,770],[1034,691]],label:'1 : 0 या 1'}]},

{key:'UI',name:'8 Screen layout',W:1000,H:700,alt:'Screen: ऊपर नाम, बीच में chat और दाईं तरफ़ मिलते tickets, नीचे input box और उसके नीचे recent और common सवाल',nodes:[
 n('h',12,12,976,54,'java','Service Incident Assistant'),
 n('ch',12,82,620,400,'panel',''),n('u',312,98,304,44,'good','irn not generated'),n('b',28,158,380,48,'plain','Which screen are you on?'),
 n('c1',28,220,150,42,'person','Create invoice'),n('c2',190,220,140,42,'person','Print invoice'),n('c3',342,220,110,42,'person','Not sure'),
 n('st',28,284,588,120,'db','Step 1 of 3   (Approved)',['Open the invoice and check the e-invoice status.','What does it show?']),
 n('b1',28,420,150,42,'person','Processed'),n('b2',190,420,150,42,'person','Not processed'),n('b3',352,420,170,42,'person','Explain more'),
 n('si',648,82,340,400,'group','Similar incidents'),
 n('i1',664,130,308,84,'plain','IRN not generated',['82% similar, Resolved']),n('i2',664,226,308,84,'plain','IRN error on save',['75% similar, Closed']),n('i3',664,322,308,84,'plain','e-invoice pending',['64% similar, Closed']),
 n('in',12,500,820,64,'person','Type your problem, with any error code'),n('sd',848,500,140,64,'java','Send'),
 n('l1',12,582,130,42,'label','Your recent'),n('r1',152,582,250,42,'plain','Receipt not printing'),n('r2',414,582,250,42,'plain','Job card not closing'),
 n('l2',12,640,130,42,'label','Common'),n('m1',152,640,250,42,'plain','IRN not generated'),n('m2',414,640,250,42,'plain','Part stock showing zero'),n('m3',676,640,250,42,'plain','Password reset fails')],edges:[]}];

const esc=s=>String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
const K={person:['#ffffff','#10131a','#10131a'],plain:['#f0f2f5','#5b6472','#10131a'],java:['#0b4f8a','#0b4f8a','#ffffff'],py:['#10131a','#10131a','#ffffff'],db:['#dcebf8','#0b4f8a','#10131a'],good:['#dcebf8','#0b4f8a','#10131a'],warn:['#fde8ea','#c1121f','#10131a'],group:['#ffffff','#0b4f8a','#0b4f8a'],panel:['#ffffff','#5b6472','#10131a'],zone:['none','#5b6472','#5b6472'],lane:['none','#5b6472','#10131a'],later:['#ffffff','#5b6472','#10131a'],label:['none','none','#10131a']};
const top=k=>k==='group'||k==='zone'||k==='lane', dashed=k=>k==='zone'||k==='lane'||k==='later';
const P=(d,s)=>{const [id,side,o]=s.split(' '),q=d.nodes.find(k=>k.id===id);if(!q)throw Error(s);const H='lr'.includes(side),mid=H?q.y+q.h/2:q.x+q.w/2,v=!o?mid:o[0]==='='?+o.slice(1):mid+ +o;
 const p=H?[side==='l'?q.x:q.x+q.w,v]:[v,side==='t'?q.y:q.y+q.h];return{p,id,f:[(p[0]-q.x)/q.w,(p[1]-q.y)/q.h]}};
const points=(d,e)=>e.pts||[P(d,e.a).p,...e.via,P(d,e.b).p];
const longest=p=>p.slice(1).map((b,i)=>[p[i],b]).sort((x,y)=>Math.hypot(y[1][0]-y[0][0],y[1][1]-y[0][1])-Math.hypot(x[1][0]-x[0][0],x[1][1]-x[0][1]))[0];

function svg(d){const v=(k,i)=>`var(--${k}${i})`,id='ar'+d.key;let s='';
 for(const q of d.nodes||[]){const cx=q.x+q.w/2,c=v(q.kind,2);
  s+=`<rect x="${q.x}" y="${q.y}" width="${q.w}" height="${q.h}" rx="8" fill="${v(q.kind,0)}" stroke="${v(q.kind,1)}" stroke-width="2"${dashed(q.kind)?' stroke-dasharray="7 6"':''}/>`;
  if(q.kind==='zone')s+=`<text x="${q.x+q.w-12}" y="${q.y+25}" text-anchor="end" font-size="16" fill="${c}">${esc(q.title)}</text>`;
  else if(q.kind==='lane')s+=`<text x="${q.x+14}" y="${q.y+27}" font-size="17" font-weight="700" fill="${c}">${esc(q.title)}</text>`;
  else{const y0=top(q.kind)?q.y+30:q.y+q.h/2-q.sub.length*11+6;s+=`<text x="${cx}" y="${y0}" text-anchor="middle" font-size="18" font-weight="700" fill="${c}">${esc(q.title)}</text>`+q.sub.map((t,i)=>`<text x="${cx}" y="${y0+24+i*22}" text-anchor="middle" font-size="16" fill="${c}">${esc(t)}</text>`).join('')}}
 for(const [t,x,y,w,rows] of d.tables||[])s+=`<rect x="${x}" y="${y}" width="${w}" height="${36+rows.length*25}" fill="${v('person',0)}" stroke="${v('java',1)}" stroke-width="2"/><rect x="${x}" y="${y}" width="${w}" height="34" fill="${v('java',0)}"/><text x="${x+12}" y="${y+23}" font-size="18" font-weight="700" fill="#fff">${t}</text>`+rows.map((r,i)=>`<text x="${x+12}" y="${y+55+i*25}" font-size="16" fill="${v('person',2)}"${/[PF]K/.test(r)?' font-weight="700"':''}>${esc(r)}</text>`).join('');
 for(const e of d.edges){const p=points(d,e);s+=`<polyline points="${p.map(q=>q.join()).join(' ')}" fill="none" stroke="currentColor" stroke-width="2"${e.dash?' stroke-dasharray="7 6"':''} marker-end="url(#${id})"/>`;
  if(e.label){const[a,b]=longest(p),h=a[1]===b[1],x=(a[0]+b[0])/2,y=(a[1]+b[1])/2;s+=h?`<text x="${x}" y="${y-9}" text-anchor="middle" font-size="15" fill="currentColor">${esc(e.label)}</text>`:`<text x="${x+9}" y="${y+5}" font-size="15" fill="currentColor">${esc(e.label)}</text>`}}
 return `<svg viewBox="0 0 ${d.W} ${d.H}" style="min-width:${Math.round(d.W*.76)}px" role="img" aria-label="${esc(d.alt)}"><defs><marker id="${id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L10 5L0 10z" fill="currentColor"/></marker></defs>${s}</svg>`}

function drawio(d,pi){let c=0;const cells=[],F='fontFamily=Nirmala UI;';
 const box=(x,y,w,h,val,st,id=`p${pi}_c${++c}`)=>cells.push(`<mxCell id="${id}" value="${esc(val)}" style="${st}" vertex="1" parent="1"><mxGeometry x="${x}" y="${y}" width="${w}" height="${h}" as="geometry"/></mxCell>`);
 for(const q of d.nodes||[]){const k=K[q.kind];box(q.x,q.y,q.w,q.h,`<b>${esc(q.title)}</b>`+q.sub.map(t=>'<br>'+esc(t)).join(''),`rounded=1;arcSize=6;whiteSpace=wrap;html=1;fillColor=${k[0]};strokeColor=${k[1]};fontColor=${k[2]};fontSize=15;strokeWidth=2;${F}${top(q.kind)?'verticalAlign=top;':''}${dashed(q.kind)?'dashed=1;':''}${q.kind==='zone'?'align=right;spacingRight=10;':q.kind==='lane'?'align=left;spacingLeft=10;':''}`,`p${pi}_${q.id}`)}
 for(const [t,x,y,w,rows] of d.tables||[]){box(x,y,w,34,`<b>${t}</b>`,`html=1;align=left;spacingLeft=10;fillColor=#0b4f8a;strokeColor=#0b4f8a;fontColor=#ffffff;fontSize=16;${F}`);rows.forEach((r,i)=>box(x,y+34+i*25,w,25,/[PF]K/.test(r)?`<b>${esc(r)}</b>`:esc(r),`html=1;align=left;spacingLeft=10;fillColor=#ffffff;strokeColor=#9db8d0;fontColor=#10131a;fontSize=14;${F}`))}
 for(const e of d.edges){const p=points(d,e),[a,b]=longest(p),h=a[1]===b[1],mid=p.slice(1,-1).map(([x,y])=>`<mxPoint x="${x}" y="${y}"/>`).join('');let link='',st='';
  if(e.a){const A=P(d,e.a),B=P(d,e.b);link=`source="p${pi}_${A.id}" target="p${pi}_${B.id}"`;st=`exitX=${A.f[0]};exitY=${A.f[1]};exitDx=0;exitDy=0;entryX=${B.f[0]};entryY=${B.f[1]};entryDx=0;entryDy=0;`}
  const z=p.at(-1);cells.push(`<mxCell id="p${pi}_e${++c}" value="${esc(e.label||'')}" style="endArrow=block;endFill=1;html=1;rounded=0;strokeWidth=2;strokeColor=#10131a;fontColor=#10131a;fontSize=13;labelBackgroundColor=none;${h?'verticalAlign=bottom;':'align=left;spacingLeft=6;'}${e.dash?'dashed=1;':''}${st}${F}" edge="1" parent="1" ${link}><mxGeometry relative="1" as="geometry"><mxPoint x="${p[0][0]}" y="${p[0][1]}" as="sourcePoint"/><mxPoint x="${z[0]}" y="${z[1]}" as="targetPoint"/>${mid?`<Array as="points">${mid}</Array>`:''}</mxGeometry></mxCell>`)}
 return `<diagram id="d${pi}" name="${esc(d.name)}"><mxGraphModel dx="1000" dy="600" grid="1" gridSize="10" page="1" pageWidth="1200" pageHeight="860" math="0" shadow="0"><root><mxCell id="0"/><mxCell id="1" parent="0"/>${cells.join('')}</root></mxGraphModel></diagram>`}
fs.writeFileSync(out+'/architecture.drawio',`<mxfile host="app.diagrams.net">${D.map(drawio).join('')}</mxfile>`);

const tri=s=>new Set(s.toLowerCase().split(/[^\p{L}\p{N}]+/u).filter(Boolean).flatMap(w=>{const p='  '+w+' ';return[...Array(p.length-2)].map((_,i)=>p.slice(i,i+3))}));
const sim=(a,b)=>{a=tri(a);b=tri(b);const k=[...a].filter(x=>b.has(x)).length;return Math.round(100*k/(a.size+b.size-k))};
const S={S1:sim('irn not genrated','irn not generated'),S2:sim('bill not coming from system','invoice not generated')};console.log(S);
const tpl=dir+'/page.html';if(process.argv[2]!=='nopage'){let h=fs.readFileSync(tpl,'utf8');for(const d of D)h=h.replaceAll(`{{${d.key}}}`,()=>svg(d));for(const k in S)h=h.replaceAll(`{{${k}}}`,S[k]);if(h.includes('{{'))throw Error('खाली जगह '+h.match(/{{.*?}}/));fs.writeFileSync(out+'/index.html',h)}
