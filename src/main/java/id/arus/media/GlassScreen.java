package id.arus.media;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.PathInterpolator;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;

abstract class GlassScreen extends Activity {
    static final int INK=0xff10204b, SUB=0xff384c76, BLUE=0xff114cce, WHITE=0xffffffff;
    final Typeface medium=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    final Typeface bold=Typeface.create("sans-serif",Typeface.BOLD);
    final int[] point=new int[2];
    ScrollView scroll;
    LinearLayout page;
    Bitmap frost;

    int dp(int n){return n<0?n:Math.round(n*getResources().getDisplayMetrics().density);}
    void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
    <T extends View>T put(LinearLayout p,T v,int width,int height,float weight,int top){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(width),dp(height),weight);
        lp.topMargin=dp(top);
        p.addView(v,lp);
        return v;
    }
    <T extends View>T add(LinearLayout p,T v,int top){
        return put(p,v,MATCH_PARENT,WRAP_CONTENT,0,top);
    }
    LinearLayout row(LinearLayout p,int top){
        LinearLayout r=add(p,new LinearLayout(this),top);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }
    TextView text(String s,int size,int color,Typeface face){
        TextView t=new TextView(this);
        t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(face);
        t.setIncludeFontPadding(false);
        t.setLetterSpacing(size>=22?-.035f:-.01f);
        return t;
    }
    TextView label(LinearLayout p,String s,int size,int color){
        return put(p,text(s,size,color,medium),0,WRAP_CONTENT,1,0);
    }
    Drawable icon(int res,int size,int tint){
        Drawable d=getDrawable(res).mutate();
        d.setBounds(0,0,dp(size),dp(size));
        if(tint!=0)d.setTint(tint);
        return d;
    }
    void leading(TextView t,int res,int size,int color){
        t.setCompoundDrawablesRelative(icon(res,size,color),null,null,null);
        t.setCompoundDrawablePadding(dp(8));
    }
    GradientDrawable shape(int radius,int fill,int border){
        GradientDrawable d=new GradientDrawable();
        d.setCornerRadius(dp(radius));d.setColor(fill);
        if(border!=0)d.setStroke(dp(1),border);
        return d;
    }
    void tap(View v,int radius,View.OnClickListener listener){
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(0x25345ad1),null,shape(radius,WHITE,0)));
        v.setFocusable(true);
        v.setOnClickListener(listener);
    }
    ImageButton tool(LinearLayout p,int res,String title,View.OnClickListener click){
        ImageButton b=put(p,new ImageButton(this),48,48,0,0);
        b.setBackground(null);b.setContentDescription(title);b.setImageDrawable(icon(res,24,INK));
        pad(b,0,0);tap(b,24,click);
        return b;
    }
    void surface(View v,int radius,int color){
        v.setBackground(shape(radius,color,0xbfffffff));
        v.setOutlineSpotShadowColor(0xff36549e);
        v.setOutlineAmbientShadowColor(0xff4360a1);
        v.setElevation(dp(5));v.setClipToOutline(true);
    }
    void screen(){
        Window window=getWindow();
        window.setStatusBarColor(0);
        window.setNavigationBarColor(0);
        window.setNavigationBarContrastEnforced(false);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        frost=BitmapFactory.decodeResource(getResources(),R.drawable.frost);
        scroll=new ScrollView(this);
        scroll.setBackgroundResource(R.drawable.tide);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOnApplyWindowInsetsListener((v,w)->{
            int side=Math.max(0,(v.getResources().getDisplayMetrics().widthPixels-dp(580))/2);
            v.setPadding(side+w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),
                    side+w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());
            return w;
        });
        page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20),dp(18),dp(20),dp(32));
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        setContentView(scroll);
        scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{
            for(int i=0;i<page.getChildCount();i++){
                View child=page.getChildAt(i);
                if(child instanceof Glass)child.invalidate();
            }
        });
    }
    // Sample the pre-blurred wallpaper at the panel's position, avoiding a live blur pass.
    class Glass extends LinearLayout {
        final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
        final Rect dest=new Rect();
        final GradientDrawable tint=shape(28,0,0xbfffffff);
        Glass(int top){
            super(GlassScreen.this);
            setOrientation(VERTICAL);
            surface(this,28,WHITE);
            setWillNotDraw(false);
            tint.setColors(new int[]{0xbfffffff,0x91eff7ff,0xbbe8f1ff});
            tint.setOrientation(GradientDrawable.Orientation.TL_BR);
            add(page,this,top);
            pad(this,16,16);
        }
        @Override protected void onDraw(Canvas c){
            getLocationInWindow(point);
            dest.set(-point[0],-point[1],scroll.getWidth()-point[0],scroll.getHeight()-point[1]);
            c.drawBitmap(frost,null,dest,paint);
            tint.setBounds(0,0,getWidth(),getHeight());tint.draw(c);
        }
    }
    class Segments extends FrameLayout {
        final View thumb;
        final LinearLayout[] tabs=new LinearLayout[2];
        final int inset=dp(4);
        boolean right;
        Segments(String a,String b,int i,int j,boolean source,View.OnClickListener onSelect){
            super(GlassScreen.this);
            setBackground(shape(25,0x1e183872,0x22ffffff));
            thumb=new View(GlassScreen.this);
            surface(thumb,22,0xfaffffff);
            addView(thumb,new FrameLayout.LayoutParams(0,MATCH_PARENT));
            LinearLayout choices=new LinearLayout(GlassScreen.this);
            choices.setTranslationZ(dp(6));
            addView(choices,new FrameLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT));
            for(int n=0;n<2;n++){
                LinearLayout t=tabs[n]=put(choices,new LinearLayout(GlassScreen.this),0,MATCH_PARENT,1,0);
                t.setGravity(Gravity.CENTER);t.setMinimumHeight(dp(48));
                pad(t,2,10);
                TextView title=put(t,text(n==0?a:b,source?16:14,INK,medium),WRAP_CONTENT,WRAP_CONTENT,0,0);
                title.setGravity(Gravity.CENTER);
                leading(title,n==0?i:j,source?23:17,source?0:INK);
                tap(t,24,v->{select(v==tabs[1]);onSelect.onClick(v);});
            }
            select(false);
        }
        @Override protected void onMeasure(int w,int h){
            super.onMeasure(w,h);
            thumb.measure(MeasureSpec.makeMeasureSpec(Math.max(0,getMeasuredWidth()/2-inset*2),MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0,getMeasuredHeight()-inset*2),MeasureSpec.EXACTLY));
        }
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){
            thumb.animate().cancel();thumb.setTranslationX(inset+(right?w/2f:0));thumb.setTranslationY(inset);
        }
        void select(boolean second){
            right=second;
            for(int n=0;n<2;n++){
                boolean selected=second==(n==1);
                tabs[n].setSelected(selected);
                ((TextView)tabs[n].getChildAt(0)).setTextColor(selected?INK:SUB);
            }
            if(getWidth()>0)thumb.animate().translationX(inset+(right?getWidth()/2f:0))
                .setDuration(ValueAnimator.areAnimatorsEnabled()?235:0).setInterpolator(new PathInterpolator(.2f,0,.1f,1)).start();
        }
    }
}