package ru.karmanchik.pet

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.*

data class PetInk(val dark:Color,val body:Color,val top:Color,val ear:Color,val shiny:Color)
fun Species.ink()=when(this){
 Species.MISO->PetInk(Color(0xff502e68),Color(0xfff39fc4),Color(0xffffd1df),Color(0xffffedf3),Color(0xffba70bb))
 Species.BLOB->PetInk(Color(0xff26605d),Color(0xff7ddac7),Color(0xffb6f7ce),Color(0xffecffe6),Color(0xff50a7ad))
 Species.FOXY->PetInk(Color(0xff653e63),Color(0xffffa780),Color(0xffffd595),Color(0xffffe8d2),Color(0xfff58384))
 Species.BIP->PetInk(Color(0xff354271),Color(0xffa4acf0),Color(0xffdfe2ff),Color(0xfff5f2ff),Color(0xff7086cd))
}
@Composable fun PetArt(s:Species,modifier:Modifier=Modifier,sleep:Boolean=false,energy:Double=100.0,
                      effect:String="",pulse:Int=0,compact:Boolean=false){
 val travel=rememberInfiniteTransition(label="дыхание")
 val breath by travel.animateFloat(0f,1f,infiniteRepeatable(tween(if(compact)2600 else 2100,easing=EaseInOutSine),RepeatMode.Reverse),label="движение")
 val eye by travel.animateFloat(0f,1f,infiniteRepeatable(tween(3700,easing=LinearEasing)),label="моргание")
 val burst=remember { Animatable(0f) }
 LaunchedEffect(pulse){ if(pulse>0){burst.snapTo(1f);burst.animateTo(0f,tween(680,easing=EaseOutCubic))} }
 val ink=s.ink()
 Canvas(modifier){
   val unit=min(size.width/180f,size.height/150f)
   val cx=size.width/2;val cy=size.height*.51f
   val bob=if(sleep) breath*1.6f else if(compact)breath*1.7f else breath*4.6f+sin(burst.value*PI).toFloat()*10
   val closed=sleep||eye>.948f
   fun ellipse(c:Color,x:Float,y:Float,w:Float,h:Float){drawOval(c,Offset(x,y),Size(w,h))}
   fun fillShape(c:Color,block:Path.()->Unit){drawPath(Path().apply(block),c)}
   fun strokeShape(c:Color,w:Float,block:Path.()->Unit){drawPath(Path().apply(block),c,style=Stroke(w,cap=StrokeCap.Round,join=StrokeJoin.Round))}
   scale(unit,unit,Offset(cx,cy)){
    translate(cx,cy){
     ellipse(ink.dark.copy(alpha=.15f),-51f,46f,102f,14f)
     ellipse(ink.dark.copy(alpha=.08f),-63f,44f,126f,18f)
     translate(0f,-bob){
       if(s==Species.MISO||s==Species.FOXY){
        val width=if(s==Species.FOXY)64f else 55f
        fillShape(ink.dark.copy(alpha=.28f)){moveTo(-width+1,-16f);quadraticTo(-width-8,-67f,-width+9,-58f);lineTo(-18f,-40f);lineTo(18f,-40f);lineTo(width-9,-58f);quadraticTo(width+8,-67f,width-1,-16f);close()}
        fillShape(ink.top){moveTo(-width+2,-17f);quadraticTo(-width-6,-65f,-width+8,-57f);lineTo(-20f,-36f);lineTo(20f,-36f);lineTo(width-8,-57f);quadraticTo(width+6,-65f,width-2,-17f);close()}
        fillShape(ink.shiny.copy(alpha=.48f)){moveTo(-width+10,-29f);lineTo(-width+9,-48f);lineTo(-width+32,-32f);close();moveTo(width-10,-29f);lineTo(width-9,-48f);lineTo(width-32,-32f);close()}
        if(s==Species.FOXY) {
         fillShape(ink.shiny){moveTo(41f,17f);cubicTo(72f,-6f,79f,13f,72f,31f);quadraticTo(55f,47f,26f,39f);close()}
         fillShape(ink.ear){moveTo(62f,13f);quadraticTo(81f,6f,77f,26f);lineTo(73f,34f);quadraticTo(64f,31f,62f,13f);close()}
        }
       } else if(s==Species.BIP){
        drawLine(ink.dark,Offset(5f,-36f),Offset(10f,-60f),4f,StrokeCap.Round)
        drawCircle(Color(0xffffd98d),7f,Offset(10f,-62f))
        drawRoundRect(ink.shiny,Offset(-66f,-12f),Size(132f,37f),CornerRadius(15f))
       } else {
        fillShape(ink.top){moveTo(-25f,-32f);quadraticTo(-14f,-54f,5f,-68f);quadraticTo(12f,-58f,2f,-49f);quadraticTo(15f,-54f,27f,-47f);quadraticTo(30f,-41f,20f,-35f);close()}
       }
       ellipse(ink.shiny,-43f,30f,37f,23f);ellipse(ink.shiny,6f,30f,37f,23f)
       val grad=Brush.verticalGradient(listOf(ink.top,ink.body,ink.shiny),-52f,61f)
       if(s==Species.BIP)drawRoundRect(grad,Offset(-58f,-43f),Size(116f,91f),CornerRadius(32f))
       else drawOval(grad,Offset(-60f,-45f),Size(120f,92f))
       if(s==Species.BIP){
        drawRoundRect(ink.dark,Offset(-40f,-28f),Size(80f,49f),CornerRadius(18f))
        drawRoundRect(Color(0xff485784),Offset(-38f,-26f),Size(76f,45f),CornerRadius(16f))
       }
       if(s==Species.FOXY){
        fillShape(ink.ear){moveTo(-46f,14f);quadraticTo(-29f,7f,0f,19f);quadraticTo(29f,7f,46f,14f);quadraticTo(30f,40f,0f,40f);quadraticTo(-30f,40f,-46f,14f);close()}
       }
       ellipse(Color.White.copy(alpha=.36f),-44f,-29f,19f,9f)
       ellipse(ink.ear.copy(alpha=.53f),-39f,10f,16f,7f)
       ellipse(ink.ear.copy(alpha=.53f),23f,10f,16f,7f)
       val eyes=if(s==Species.BIP)Color(0xffbbf6ec)else ink.dark
       for(x in listOf(-19f,19f)){
        if(closed) strokeShape(eyes,2.7f){moveTo(x-6f,-4f);quadraticTo(x,2f,x+6f,-4f)}
        else {
         ellipse(eyes,x-5.3f,-13f,10.6f,15f)
         if(s!=Species.BIP)drawCircle(Color.White,2.1f,Offset(x-1f,-9f))
        }
       }
       if(energy<20&&!sleep) strokeShape(ink.dark,2.5f){moveTo(-4f,12f);quadraticTo(1f,7f,6f,12f)}
       else strokeShape(if(s==Species.BIP)Color(0xffb5fbe3)else ink.dark,2.7f){moveTo(-5f,7f);quadraticTo(0f,14f,5f,7f)}
       if(sleep){
        strokeShape(ink.dark.copy(alpha=.50f+breath*.2f),2.6f){moveTo(54f,-35f);lineTo(65f,-35f);lineTo(55f,-24f);lineTo(66f,-24f)}
        strokeShape(ink.dark.copy(alpha=.40f+breath*.3f),2.6f){moveTo(66f,-53f);lineTo(74f,-53f);lineTo(66f,-45f);lineTo(74f,-45f)}
       }
       if(burst.value>.03f&&!compact){
        val progress=1-burst.value
        repeat(5){i->
         val a=(i*1.57-1.6)
         val x=(cos(a)*(42+progress*33)).toFloat()
         val y=(sin(a)*(34+progress*36)).toFloat()-11
         val c=when(effect){"wash"->Color(0xff8cdef0);"feed"->Color(0xffffc986);else->Color(0xff9183ef)}
         spark(c.copy(alpha=.92f*burst.value),x,y,4.0f+i%2)
        }
       }
     }
    }
   }
 }
}
internal fun DrawScope.spark(c:Color,x:Float,y:Float,r:Float){
 drawPath(Path().apply{moveTo(x,y-r);quadraticTo(x+r*.16f,y-r*.18f,x+r,y);quadraticTo(x+r*.16f,y+r*.18f,x,y+r);quadraticTo(x-r*.16f,y+r*.18f,x-r,y);quadraticTo(x-r*.16f,y-r*.18f,x,y-r);close()},c)
}
@Composable fun RoomLights(modifier:Modifier=Modifier,sleep:Boolean){
 val flow=rememberInfiniteTransition(label="комната")
 val blink by flow.animateFloat(0f,1f,infiniteRepeatable(tween(3200,easing=EaseInOutSine),RepeatMode.Reverse),label="свет")
 Canvas(modifier){
   val c=if(sleep)Color(0xffa2b3ff)else Color(0xffa798f5)
   for(i in 0..10){
     val fx=(((i+1)*37)%105)/104f
     val fy=(((i+1)*53)%103)/102f*.72f+.08f
     spark(c.copy(alpha=.18f+blink*.36f*(i%3+1)/3),size.width*fx,size.height*fy,(2.3f+(i%3)*1.25f)*density)
   }
   drawOval(c.copy(alpha=if(sleep).13f else .20f),Offset(size.width*.12f,size.height*.52f),Size(size.width*.76f,size.height*.38f))
   drawOval(Color.White.copy(alpha=.10f),Offset(size.width*.21f,size.height*.59f),Size(size.width*.58f,size.height*.23f),style=Stroke(1.5f*density))
 }
}
