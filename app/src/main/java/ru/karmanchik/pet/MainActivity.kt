package ru.karmanchik.pet

import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.random.Random

private val NightInk=Color(0xff24223e)
private val Lilac=Color(0xff6855d5)
private val Muted=Color(0xff625d79)
private val Paper=Color(0xfff1f1ff)
private val Mint=Color(0xff417f68)
private val CardShape=RoundedCornerShape(24.dp)

class MainActivity : ComponentActivity() {
 private var active by mutableStateOf(false)
 override fun onCreate(savedInstanceState:Bundle?){
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val disk=PetDisk(this)
    setContent { MaterialTheme(colorScheme=lightColorScheme(primary=Lilac,onPrimary=Color.White,background=Paper,
        surface=Color.White,onSurface=NightInk,secondary=Mint,surfaceVariant=Color(0xffeeecff))){
       PocketPet(disk,active)
    } }
 }
 override fun onResume(){super.onResume();active=true}
 override fun onPause(){active=false;super.onPause()}
}
private class PetDisk(ctx:Context){
 private val pref=ctx.getSharedPreferences("pocket_pet",Context.MODE_PRIVATE)
 fun read():Pet?=runCatching {
    val p=JSONObject(pref.getString("pet",null)?:return null)
    val kind=Species.valueOf(p.getString("species"))
    val t=p.getLong("since").coerceAtLeast(0)
    fun stat(name:String,def:Double)=p.optDouble(name,def).takeIf(Double::isFinite)?.coerceIn(0.0,100.0)?:def
    Pet(kind,p.optString("name",kind.title).trim().take(18).ifBlank{kind.title},stat("fed",82.0),stat("clean",90.0),
      stat("mood",75.0),stat("energy",84.0),p.optInt("xp").coerceIn(0,99999),t,p.optLong("touched",t).coerceAtLeast(t),p.optBoolean("sleeping"),
      p.optInt("high").coerceIn(0,30),p.optInt("gains").coerceIn(0,99999),p.optInt("played").coerceIn(0,99999),
      p.optInt("rested").coerceIn(0,99999),Personality.entries.firstOrNull{it.name==p.optString("personality")})
 }.getOrNull()
 fun save(p:Pet){
    pref.edit().putString("pet",JSONObject().put("species",p.species.name).put("name",p.name).put("fed",p.fed)
       .put("clean",p.clean).put("mood",p.mood).put("energy",p.energy).put("xp",p.xp).put("since",p.since)
       .put("touched",p.touched).put("sleeping",p.sleeping).put("high",p.high).put("gains",p.gains).put("played",p.played).put("rested",p.rested)
       .put("personality",p.personality?.name).toString()).apply()
 }
 fun remove(){pref.edit().remove("pet").apply()}
}

@Composable
private fun PocketPet(disk:PetDisk,active:Boolean){
 var pet by remember { mutableStateOf(disk.read()?.let{PetLife.advance(it,System.currentTimeMillis())}) }
 var selected by rememberSaveable { mutableStateOf(Species.MISO.name) }
 var name by rememberSaveable { mutableStateOf("") }
 var reset by rememberSaveable { mutableStateOf(false) }
 var game by rememberSaveable { mutableStateOf(false) }
 var gameId by rememberSaveable { mutableIntStateOf(0) }
 var pulse by remember { mutableIntStateOf(0) }
 var effect by remember { mutableStateOf("") }
 var toast by remember { mutableStateOf("") }
 val feedback=LocalHapticFeedback.current
 val s=Species.valueOf(selected)
 val p=pet
 fun set(v:Pet){pet=v;disk.save(v)}
 fun show(message:String){toast=message;pulse++}
 LaunchedEffect(active,p?.species,p?.since){
    if(active)while(pet!=null){
      pet?.let { val n=PetLife.advance(it,System.currentTimeMillis());if(n!=it)set(n) }
      delay(20_000)
    }
 }
 LaunchedEffect(pulse){ if(pulse>0){delay(3600);toast=""} }
 BackHandler(game||reset){if(game)game=false else reset=false}
 fun care(kind:Care){
    val old=pet?:return
    val advanced=PetLife.advance(old,System.currentTimeMillis())
    val v=PetLife.care(advanced,kind,advanced.touched)
    set(v)
    if(v.gains==advanced.gains){
        show(if(advanced.sleeping)"Тсс. Питомец спит." else when(kind){
           Care.FEED->"Питомец уже сыт.";Care.WASH->"Здесь уже чисто.";Care.PLAY->"Сначала немного сна.";Care.SLEEP->"Сил пока хватает."
        });return
    }
    effect=when(kind){Care.FEED->"feed";Care.WASH->"wash";else->"spark"}
    feedback.performHapticFeedback(HapticFeedbackType.LongPress)
    show(when(kind){Care.FEED->"Ням! Вкусно.";Care.WASH->"Чисто, как после дождя.";Care.PLAY->"Вот это прыжок!";Care.SLEEP->if(v.sleeping)"Тихо. Укладываемся." else "Доброе утро!"})
 }
 Scaffold(containerColor=Paper){scaffold->
  val bg=Brush.verticalGradient(listOf(Color(0xffe6e2ff),Color(0xfff4f3ff),Color(0xffeeeaf3)))
  Column(Modifier.fillMaxSize().background(bg).padding(scaffold).verticalScroll(rememberScrollState()).padding(horizontal=16.dp,vertical=10.dp),
      verticalArrangement=Arrangement.spacedBy(14.dp)){
   TopPocket(onReset=if(p!=null&&!game){{reset=true}}else null)
   when {
    p==null->Adoption(s,name,{name=it.take(18)},{selected=it.name},
       {set(PetLife.hatch(s,name,System.currentTimeMillis()));show("Привет! Теперь мы вместе.")})
    game->key(gameId){Stars(active,p.high,onExit={game=false},onDone={score->
       game=false
       val old=pet
       if(old!=null)set(PetLife.game(old,score,System.currentTimeMillis()))
       effect="spark";show(if(score>0)"Ты поймал звёзд: $score." else "В следующий раз звёзды поймаются.")
    })}
    else->{
     PetRoom(p,toast,pulse,effect)
     Stats(p)
     Text("Уход",fontSize=22.sp,fontWeight=FontWeight.Bold,color=NightInk,modifier=Modifier.semantics{heading()})
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
         ActionCard("●","Кормить",Color(0xffffebd7),Modifier.weight(1f),!p.sleeping){care(Care.FEED)}
         ActionCard("✧","Умыть",Color(0xffd9f9f2),Modifier.weight(1f),!p.sleeping){care(Care.WASH)}
         ActionCard(if(p.sleeping)"☀"else"☾",if(p.sleeping)"Разбудить" else "Спать",Color(0xffece6ff),Modifier.weight(1f),true){care(Care.SLEEP)}
     }
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
      Button({care(Care.PLAY)},Modifier.weight(1f).heightIn(min=49.dp),enabled=!p.sleeping&&p.energy>=8,
        colors=ButtonDefaults.buttonColors(containerColor=Color(0xff273052))){Text("♡ Поиграть",fontWeight=FontWeight.Bold)}
      Button({gameId++;game=true},Modifier.weight(1f).heightIn(min=49.dp),enabled=!p.sleeping&&p.energy>=8){Text("✦ Лови звёзды",fontWeight=FontWeight.Bold)}
     }
     if(p.sleeping)Text("Во сне силы восстанавливаются, даже когда приложение закрыто.",color=Muted)
     Text("Сохраняется на этом телефоне · день "+p.days,color=Muted,fontSize=13.sp,modifier=Modifier.padding(bottom=10.dp))
    }
   }
  }
 }
 if(reset)AlertDialog(onDismissRequest={reset=false},title={Text("Новый питомец?")},text={Text("Текущий питомец и его прогресс будут удалены с этого телефона.")},
  confirmButton={TextButton({disk.remove();pet=null;reset=false;name="";toast=""}){Text("Начать заново")}},
  dismissButton={TextButton({reset=false}){Text("Отмена")}})
}

@Composable private fun TopPocket(onReset:(()->Unit)?){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)){
   Box(Modifier.size(49.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(Color(0xff8c79f7),Lilac))),contentAlignment=Alignment.Center){
     Text("✦",color=Color(0xffffefb9),fontSize=25.sp)
   }
   Column(Modifier.weight(1f)){
    Text("Карманчик",color=NightInk,fontSize=28.sp,fontWeight=FontWeight.Black,letterSpacing=(-.8).sp)
    Text("ВИРТУАЛЬНЫЙ ПИТОМЕЦ",fontSize=10.sp,fontWeight=FontWeight.ExtraBold,color=Muted,letterSpacing=1.5.sp)
   }
   if(onReset!=null)TextButton(onReset){Text("Настройки",fontSize=12.sp)}
 }
}
@Composable private fun Adoption(pet:Species,name:String,onName:(String)->Unit,pick:(Species)->Unit,hatch:()->Unit){
 Text("Кто вылупится?",fontSize=29.sp,letterSpacing=(-.65).sp,fontWeight=FontWeight.Black,color=NightInk,modifier=Modifier.semantics{heading()})
 Text("Четыре характера. Один маленький друг, который ждёт тебя в кармане.",color=Muted,lineHeight=21.sp)
 Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
  for(pair in Species.entries.chunked(2))Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
    for(item in pair){
     val on=item==pet
     Surface(Modifier.weight(1f).clip(RoundedCornerShape(19.dp)).selectable(on,onClick={pick(item)}),
      shape=RoundedCornerShape(19.dp),color=if(on)Color(0xfffaf7ff)else Color.White.copy(alpha=.78f),
      border=BorderStroke(if(on)2.dp else 1.dp,if(on)Lilac else Color(0xffded8f1))){
       Column(Modifier.padding(9.dp),verticalArrangement=Arrangement.spacedBy(1.dp),horizontalAlignment=Alignment.CenterHorizontally){
        PetArt(item,Modifier.fillMaxWidth().height(73.dp),compact=true)
        Text(item.title,fontWeight=FontWeight.Black,color=NightInk)
        Text(item.kind,fontSize=11.sp,fontWeight=FontWeight.SemiBold,color=if(on)Lilac else Muted,maxLines=1,overflow=TextOverflow.Ellipsis)
       }
     }
    }
  }
 }
 Text(pet.line,color=Muted,modifier=Modifier.padding(start=3.dp))
 OutlinedTextField(name,onName,label={Text("Имя питомца")},placeholder={Text(pet.title)},singleLine=true,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(17.dp))
 Button(hatch,Modifier.fillMaxWidth().heightIn(min=54.dp),shape=RoundedCornerShape(18.dp)){Text("Вылупить питомца",fontSize=16.sp,fontWeight=FontWeight.Bold)}
 Text("Без рекламы и аккаунта. Яйцо ждёт тебя даже без интернета.",fontSize=13.sp,color=Muted)
}

@Composable private fun PetRoom(p:Pet,toast:String,pulse:Int,effect:String){
 val grad=if(p.sleeping)listOf(Color(0xff272449),Color(0xff483a75),Color(0xff554b8e)) else listOf(Color(0xfffaf5ff),Color(0xffded5fb),Color(0xffc6b6f2))
 val text=if(p.sleeping) Color(0xffffeefc)else NightInk
 val label=p.personality?.let{it.title+if(p.sleeping) "" else " · "+it.greeting} ?: "Характер формируется"
 val bounce=if(!p.sleeping&&p.personality!=null){
    val motion=rememberInfiniteTransition(label="характер")
    val phase by motion.animateFloat(0f,1f,infiniteRepeatable(tween(if(p.personality==Personality.PLAYFUL)440 else 1450,easing=FastOutSlowInEasing),RepeatMode.Reverse),label="движение")
    phase
 } else 0f
 val hop=if(!p.sleeping&&p.personality==Personality.PLAYFUL) bounce*16 else 0f
 val tilt=if(!p.sleeping&&p.personality==Personality.SLEEPY) (bounce-.5f)*14 else 0f
 val ageSize by animateDpAsState(when(p.stage){"Взрослый"->192.dp;"Подросток"->177.dp;else->161.dp},label="рост")
 Box(Modifier.fillMaxWidth().shadow(10.dp,CardShape).clip(CardShape).background(Brush.linearGradient(grad)).height(240.dp)){
  RoomLights(Modifier.fillMaxSize(),p.sleeping)
  Row(Modifier.fillMaxWidth().padding(15.dp),horizontalArrangement=Arrangement.SpaceBetween){
   Column(Modifier.weight(1f)){
    Text(p.name,fontWeight=FontWeight.Black,fontSize=24.sp,color=text,maxLines=1,overflow=TextOverflow.Ellipsis)
    Text(p.species.kind,fontWeight=FontWeight.SemiBold,color=text.copy(alpha=.73f),fontSize=12.sp)
    Text(label,fontWeight=FontWeight.SemiBold,color=text.copy(alpha=.73f),fontSize=12.sp)
   }
   Surface(color=Color.White.copy(alpha=if(p.sleeping).18f else .62f),shape=CircleShape){
    Text((if(p.sleeping) "☾ " else "✦ ")+p.stage,Modifier.padding(horizontal=11.dp,vertical=7.dp),fontWeight=FontWeight.Bold,color=text,fontSize=12.sp)
   }
  }
  PetArt(p.species,Modifier.align(Alignment.Center).offset(y=(14f-hop).dp).rotate(tilt).size(ageSize,ageSize*.84f),
    sleep=p.sleeping,energy=p.energy,effect=effect,pulse=pulse)
  AnimatedVisibility(visible=toast.isNotEmpty(),modifier=Modifier.align(Alignment.BottomCenter).padding(10.dp),enter=fadeIn()+slideInVertically{it/2},exit=fadeOut()){
    Surface(color=Color.White.copy(alpha=.89f),shape=CircleShape){
      Text(toast,Modifier.padding(horizontal=12.dp,vertical=6.dp).semantics{liveRegion=LiveRegionMode.Polite},color=NightInk,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
    }
  }
 }
}
@Composable private fun Stats(p:Pet){
 val stats=listOf(Triple("Сытость",p.fed,Color(0xffb76240)),Triple("Чистота",p.clean,Color(0xff317c73)),
    Triple("Радость",p.mood,Color(0xff954c86)),Triple("Энергия",p.energy,Color(0xff655ac6)))
 Surface(color=Color.White.copy(alpha=.84f),shape=CardShape,border=BorderStroke(1.dp,Color(0xffe2dced))){
  Column(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   for(pair in stats.chunked(2))Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
    for((n,v,c) in pair){
     val animated by animateFloatAsState((v.toFloat()/100f).coerceIn(0f,1f),label=n)
     Column(Modifier.weight(1f).semantics(mergeDescendants=true){stateDescription=v.toInt().toString()+" из 100"}){
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
       Text(n,color=NightInk,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
       Text(v.toInt().toString(),color=c,fontSize=12.sp,fontWeight=FontWeight.Bold)
      }
      Box(Modifier.padding(top=4.dp).fillMaxWidth().height(6.dp).clip(CircleShape).background(c.copy(alpha=.13f))){
       Box(Modifier.fillMaxWidth(animated).fillMaxHeight().background(c))
      }
     }
    }
   }
  }
 }
}
@Composable private fun ActionCard(icon:String,label:String,tint:Color,modifier:Modifier,enabled:Boolean,onClick:()->Unit){
 Surface(modifier.clip(RoundedCornerShape(17.dp)).clickable(enabled=enabled,role=Role.Button,onClick=onClick),
  shape=RoundedCornerShape(17.dp),color=tint.copy(alpha=if(enabled)1f else .5f),border=BorderStroke(1.dp,Color.White.copy(alpha=.9f))){
  Column(Modifier.heightIn(min=60.dp).padding(horizontal=4.dp,vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
   Text(icon,color=NightInk.copy(alpha=if(enabled)1f else .56f),fontSize=19.sp,fontWeight=FontWeight.Bold)
   Text(label,color=NightInk,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
  }
 }
}

@Composable private fun Stars(active:Boolean,best:Int,onExit:()->Unit,onDone:(Int)->Unit){
 var ms by rememberSaveable { mutableLongStateOf(18_000) }
 var score by rememberSaveable { mutableIntStateOf(0) }
 var tile by rememberSaveable { mutableIntStateOf(4) }
 var started by rememberSaveable { mutableStateOf(false) }
 var settled by rememberSaveable { mutableStateOf(false) }
 val who=LocalHapticFeedback.current
 LaunchedEffect(active,started){
    if(active&&started){
      var last=SystemClock.elapsedRealtime()
      while(ms>0){
        delay(100);val now=SystemClock.elapsedRealtime()
        ms=(ms-(now-last)).coerceAtLeast(0);last=now
      }
    }
 }
 Text("Лови звёзды",fontWeight=FontWeight.Black,fontSize=28.sp,color=NightInk)
 Text("Нажимай на звезду. После попадания она перепрыгивает на другую клетку.",color=Muted)
 Surface(color=Color.White,shape=CardShape,modifier=Modifier.fillMaxWidth()){
   Column(Modifier.padding(17.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
     Text("◴ "+((ms+999)/1000)+" сек",fontWeight=FontWeight.Bold,color=Lilac)
     Text("✦ $score",fontWeight=FontWeight.Black,color=NightInk)
     Text("Рекорд $best",color=Muted,fontSize=13.sp)
    }
    for(r in 0..2)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
      for(c in 0..2){
       val i=r*3+c;val target=i==tile&&started&&ms>0
       val tone by animateColorAsState(if(target)Color(0xffffd78d)else Color(0xffeeeaff),label="звезда")
       Box(Modifier.weight(1f).height(57.dp).clip(RoundedCornerShape(13.dp)).background(tone)
         .clickable(enabled=started&&active&&ms>0,role=Role.Button){
             if(target&&score<30){score++;tile=(tile+Random.nextInt(1,9))%9;who.performHapticFeedback(HapticFeedbackType.LongPress)}
          }.semantics { contentDescription=if(target)"Поймать звезду" else "Пустая клетка" },contentAlignment=Alignment.Center){
         if(target)Text("✦",color=Color(0xff5d3d5d),fontSize=35.sp)
       }
      }
    }
    if(!started)Button({started=true},Modifier.fillMaxWidth()){Text("Начать")}
    if(started&&ms<=0)Button({if(!settled){settled=true;onDone(score)}},Modifier.fillMaxWidth(),enabled=!settled){Text("Забрать звёзды: $score")}
    TextButton(onExit,Modifier.fillMaxWidth()){Text(if(started&&ms>0)"Выйти без результата" else "Назад")}
   }
 }
}
