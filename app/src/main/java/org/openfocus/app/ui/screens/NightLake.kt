package org.openfocus.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalContext
import org.openfocus.app.ui.AppPreferencesStore
import kotlin.math.*

/** Drawn at native resolution. The slow phase is read in the draw pass only. */
@Composable
internal fun NightLake(modifier: Modifier, scene: Int = 0, guide: Boolean = true, side: Boolean = false) {
    val context = LocalContext.current
    val still = remember { AppPreferencesStore(context).reducedMotion() }
    val phase = if (still) null else rememberInfiniteTransition(label="night").animateFloat(
        initialValue=0f, targetValue=6.2831855f,
        animationSpec=infiniteRepeatable(tween(18000, easing=LinearEasing)), label="sky")
    val colors = when (scene) {
        1 -> listOf(Color(0xff11112b),Color(0xff3e376e),Color(0xfffa9678),Color(0xfffcd796))
        2 -> listOf(Color(0xff0b0c28),Color(0xff283565),Color(0xff856fc1),Color(0xffc4bcff))
        else -> listOf(Color(0xff061422),Color(0xff103843),Color(0xff4ebd97),Color(0xffccff97))
    }
    val veil = remember(scene) { Brush.verticalGradient(listOf(Color.Transparent,
        colors.last().copy(.30f),Color.Transparent)) }
    Canvas(modifier) {
        val t=phase?.value ?: 0f
        val w=size.width
        val h=size.height
        val u=min(w,h)
        val ink=Color(0xff06171f)
        val gleam=colors.last()
        drawRect(Brush.verticalGradient(colors.take(3),endY=h*.72f))
        repeat(62) { i ->
            val a=(i*137.31f)%1f
            val b=(i*71.837f)%1f
            drawCircle(Color.White.copy(alpha=.46f+.28f*sin(i+t)),u*(.0011f+i%3*.0008f),Offset(w*a,h*b*.57f))
        }
        // A folded curtain of light, fading out at both edges.
        repeat(110) { i ->
            val x=i/109f
            val y=h*(.34f+.09f*sin(x*6+t)+.07f*sin(x*4-t))
            translate(left=x*w,top=y-h*.32f) {
                drawRect(veil,topLeft=Offset.Zero,size=Size(w/109f+1f,h*.44f),
                    alpha=sin(x*3.14159f).coerceAtLeast(0f))
            }
        }
        val moon=Offset(w*(if(side) .82f else .74f),h*.22f)
        drawCircle(Brush.radialGradient(listOf(gleam.copy(.47f),Color.Transparent),moon,u*.26f),u*.26f,moon)
        drawCircle(Color(0xfffff4ce),u*.05f,moon)
        repeat(3) { layer ->
            val ridge=Path().apply {
                moveTo(0f,h)
                for(i in 0..88){
                    val x=i/88f
                    val y=.58f+layer*.07f-.11f*abs(x-.5f)*2f+
                        .035f*sin(12*x+4*layer)+.019f*cos(27*x+layer)+.007f*sin(i*9f)
                    lineTo(w*x,h*y)
                }
                lineTo(w,h);close()
            }
            drawPath(ridge,androidx.compose.ui.graphics.lerp(colors[1],ink,.32f+layer*.3f))
        }
        drawRect(Brush.verticalGradient(listOf(colors[2].copy(.68f),ink),h*.715f,h),Offset(0f,h*.715f),Size(w,h*.285f))
        repeat(44){i->
            val y=h*(.72f+.006f*i)
            val x=moon.x+sin(i*31f+t)*u*.042f
            drawLine(gleam.copy(.32f*(1-i/46f)),Offset(x-u*.041f,y),Offset(x+u*.041f,y),u*.003f)
        }
        for(edge in 0..1) repeat(17){i->
            val f=i/17f
            val x=w*(if(edge==0) f*.36f else 1f-f*.34f)
            val y=h*(.84f-.12f*f)
            val length=u*(.12f+.19f*abs(sin(i*17f+edge)))*(1f-f*.9f)
            drawLine(ink,Offset(x,y-length),Offset(x,h),u*.008f)
            repeat(4){k->
                val r=length*(.095f+.034f*k)
                val top=y-length+k*length*.17f
                drawPath(Path().apply{moveTo(x,top);lineTo(x-r,top+length*.42f);lineTo(x+r,top+length*.42f);close()},ink)
            }
        }
        drawRect(Brush.verticalGradient(listOf(Color.Transparent,ink),h*.8f,h))
        if(guide) {
            val x=w*(if(side) .77f else .5f)
            val y=h*(if(side) .56f else .55f)+sin(t*3)*u*.018f
            val r=u*(if(side) .122f else .178f)
            val center=Offset(x,y)
            drawCircle(Brush.radialGradient(listOf(gleam.copy(.45f),Color.Transparent),center,r*2.35f),r*2.35f,center)
            // A floating seed with curled leaves and a blinking face.
            for(sign in listOf(-1,1)) {
                rotate(sign*(33f+4*sin(t*3)),Offset(x,y-r*.83f)){
                    drawOval(if(sign<0) Color(0xff8de89a) else Color(0xffc7ff83),
                        Offset(x-r*.26f,y-r*1.65f),Size(r*.52f,r*.94f))
                }
                drawOval(gleam,Offset(x+sign*r*.93f-r*.2f,y+r*.05f),Size(r*.4f,r*.49f))
            }
            drawCircle(Brush.radialGradient(listOf(Color(0xffffffe5),gleam,colors[2]),Offset(x-r*.28f,y-r*.44f),1.54f*r),r,center)
            for(sign in listOf(-1,1)) {
                val eye=x+sign*r*.33f
                val eh=if(cos(t*4)>.998f) .035f else .16f
                drawOval(ink,Offset(eye-r*.081f,y-eh*r),Size(.162f*r,eh*r*2))
                drawOval(Color(0x88ff9275),Offset(x+sign*r*.55f-r*.13f,y+r*.15f),Size(.26f*r,.13f*r))
            }
            drawArc(ink,12f,156f,false,Offset(x-r*.14f,y+r*.07f),Size(r*.28f,r*.22f),style=Stroke(r*.045f,cap=StrokeCap.Round))
        }
    }
}
