const species = [
 ['Мисо','Звёздный кот','Мурлыкает, когда рядом хорошо.'],
 ['Буль','Лунная капля','Собирает самые смешные рожицы.'],
 ['Искра','Солнечный лис','Верит: в каждом дне есть приключение.'],
 ['Бип','Карманный робот','Считает котлеты и нежные слова.']
];
const cap=(v)=>Math.min(100,Math.max(0,v));
const personalities={playful:['Непоседа','Ура! Поиграем?'],sleepy:['Соня','М-м… привет!']};
const careCount=n=>Number.isInteger(n)?Math.max(0,Math.min(99999,n)):0;
function normalizePet(p){return {...p,played:careCount(p.played),rested:careCount(p.rested),personality:Object.hasOwn(personalities,p.personality)?p.personality:null};}
function record(p,which){
 p=normalizePet(p); p[which]=careCount(p[which]+1);
 if(!p.personality){
  if(p.played>=3&&p.played-p.rested>=2)p.personality='playful';
  if(p.rested>=3&&p.rested-p.played>=2)p.personality='sleepy';
 }
 return p;
}
const stage=(p)=>p.xp>=100?'Взрослый':p.xp>=40?'Подросток':'Малыш';
function hatch(kind,name,now=Date.now()){return normalizePet({kind,name:name.trim().slice(0,18)||species[kind][0],fed:82,clean:90,mood:75,energy:84,xp:0,since:now,touched:now,sleeping:false,high:0});}
function advance(p,now=Date.now()){
 if(now<=p.touched)return p;
 const h=Math.min(now-p.touched,7*86400000)/3600000, sleep=p.sleeping?Math.min(h,(100-p.energy)/14):0, awake=h-sleep;
 return {...p,touched:now,fed:cap(p.fed-awake*4.4-sleep*1.6),clean:cap(p.clean-awake*3.1-sleep*.8),mood:cap(p.mood-awake*2.35),energy:cap(p.energy+sleep*14-awake*3),sleeping:p.sleeping&&awake===0&&p.energy+sleep*14<99.99};
}
function care(o,action,now=Date.now()){
 const p=advance(o,now);
 if(action==='sleep'&&(p.sleeping||p.energy<100))return [(p.sleeping?{...p,sleeping:false}:record({...p,sleeping:true},'rested')),p.sleeping?'Доброе утро!':'Тихо. Укладываемся.'];
 if(p.sleeping)return [p,'Тсс. Питомец спит.'];
 if(action==='feed'&&p.fed<99.5)return [{...p,fed:cap(p.fed+22),clean:cap(p.clean-1),xp:p.xp+3},'Ням! Вкусно.'];
 if(action==='wash'&&p.clean<99.5)return [{...p,clean:cap(p.clean+30),mood:cap(p.mood+2),xp:p.xp+3},'Чисто, как после дождя.'];
 if(action==='play'&&p.energy>=8&&p.mood<99.5)return [record({...p,mood:cap(p.mood+18),energy:cap(p.energy-5),xp:p.xp+4},'played'),'Вот это прыжок!'];
 return [p,({feed:'Питомец уже сыт.',wash:'Здесь уже чисто.',play:p.energy<8?'Сначала немного сна.':'Питомец уже радуется.',sleep:'Сил пока хватает.'})[action]];
}
function result(o,score,now=Date.now()){
 const p=advance(o,now);if(p.sleeping||score<=0||p.energy<8)return p; const n=Math.min(30,score);
 return record({...p,high:Math.max(p.high,n),mood:cap(p.mood+10+n/2),energy:cap(p.energy-4),xp:p.xp+5+n},'played');
}
if(typeof module!=='undefined')module.exports={hatch,advance,care,stage,result,normalizePet};
