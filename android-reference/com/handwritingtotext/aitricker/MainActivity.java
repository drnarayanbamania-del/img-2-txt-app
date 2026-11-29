package com.handwritingtotext.aitricker;

import android.R;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import defpackage.AR;
import defpackage.AbstractActivityC0362Mm;
import defpackage.AbstractC0113Dx;
import defpackage.AbstractC0368Ms;
import defpackage.AbstractC0391Nm;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1594i70;
import defpackage.AbstractC1696j80;
import defpackage.AbstractC2076mv;
import defpackage.AbstractC2139nb0;
import defpackage.BR;
import defpackage.BU;
import defpackage.Bw0;
import defpackage.C0142Ex;
import defpackage.C0171Fx;
import defpackage.C0200Gx;
import defpackage.C0209Hd;
import defpackage.C0229Hx;
import defpackage.C0258Ix;
import defpackage.C0447Pk;
import defpackage.C0681Xm;
import defpackage.C0786aI;
import defpackage.C1350fo0;
import defpackage.C1452go;
import defpackage.C1581i1;
import defpackage.C2224oM;
import defpackage.C2639sU;
import defpackage.C3;
import defpackage.C3091wt;
import defpackage.DU;
import defpackage.EU;
import defpackage.F1;
import defpackage.G70;
import defpackage.H1;
import defpackage.H70;
import defpackage.InterfaceC0398Nt;
import defpackage.JR;
import defpackage.Lr;
import defpackage.NH;
import defpackage.Nm0;
import defpackage.PJ;
import defpackage.RJ;
import defpackage.Ut0;
import defpackage.WP;
import defpackage.Y8;
import defpackage.YW;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;

/*  JADX ERROR: Error in decompile pass: KotlinMetadataDecompile
    java.lang.IllegalArgumentException: Provided Metadata instance does not have metadataVersion in it and therefore is malformed and cannot be read.
    	at kotlin.metadata.jvm.internal.JvmReadUtils.checkMetadataVersionForRead(JvmReadUtils.kt:79)
    	at kotlin.metadata.jvm.internal.JvmReadUtils.readMetadataImpl$org_jetbrains_kotlin_kotlin_metadata_jvm(JvmReadUtils.kt:46)
    	at kotlin.metadata.jvm.KotlinClassMetadata$Companion.readLenient(KotlinClassMetadata.kt:418)
    	at jadx.plugins.kotlin.metadata.utils.KotlinMetadataExtKt.getKotlinClassMetadata(KotlinMetadataExt.kt:68)
    	at jadx.plugins.kotlin.metadata.utils.KmClassWrapper$Companion.getWrapper(KmClassWrapper.kt:31)
    	at jadx.plugins.kotlin.metadata.pass.KotlinMetadataDecompilePass.visit(KotlinMetadataDecompilePass.kt:33)
    */
/* JADX INFO: loaded from: classes.dex */
@Metadata
public final class MainActivity extends AbstractActivityC0362Mm implements NH {
    public C0786aI f0;
    public volatile C1581i1 g0;
    public final Object h0 = new Object();
    public boolean i0 = false;
    public Y8 j0;
    public C0209Hd k0;

    public MainActivity() {
        k(new RJ(this));
    }

    @Override // defpackage.NH
    public final Object c() {
        return n().c();
    }

    @Override // defpackage.AbstractActivityC0362Mm, defpackage.BJ
    public final Bw0 e() {
        Bw0 bw0E = super.e();
        Lr lr = (Lr) ((InterfaceC0398Nt) AbstractC0368Ms.y(InterfaceC0398Nt.class, this));
        WP wpA = lr.a();
        C2224oM c2224oM = new C2224oM(22, lr.a, lr.b);
        bw0E.getClass();
        return new PJ(wpA, bw0E, c2224oM);
    }

    public final C1581i1 n() {
        if (this.g0 == null) {
            synchronized (this.h0) {
                try {
                    if (this.g0 == null) {
                        this.g0 = new C1581i1(this);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return this.g0;
    }

    public final Y8 o() {
        Y8 y8 = this.j0;
        if (y8 != null) {
            return y8;
        }
        AbstractC1205eN.W("appPreferences");
        throw null;
    }

    @Override // defpackage.AbstractActivityC0362Mm, defpackage.AbstractActivityC0334Lm, android.app.Activity
    public final void onCreate(Bundle bundle) {
        EU c0171Fx;
        BR br;
        int i = 2;
        p(bundle);
        C1350fo0 c1350fo0 = new C1350fo0(0, 0);
        C1350fo0 c1350fo1 = new C1350fo0(AbstractC0113Dx.a, AbstractC0113Dx.b);
        View decorView = getWindow().getDecorView();
        boolean z = (decorView.getResources().getConfiguration().uiMode & 48) == 32;
        boolean z2 = (decorView.getResources().getConfiguration().uiMode & 48) == 32;
        int i2 = Build.VERSION.SDK_INT;
        if (i2 >= 30) {
            c0171Fx = new C0258Ix();
        } else if (i2 >= 29) {
            c0171Fx = new C0229Hx();
        } else if (i2 >= 28) {
            c0171Fx = new C0200Gx();
        } else {
            c0171Fx = i2 >= 26 ? new C0171Fx() : new C0142Ex();
        }
        c0171Fx.P(c1350fo0, c1350fo1, getWindow(), decorView, z, z2);
        c0171Fx.m(getWindow());
        loop0: while (true) {
            JR jr = this.a;
            AtomicReference atomicReference = (AtomicReference) jr.b;
            br = (BR) atomicReference.get();
            if (br != null) {
                break;
            }
            Nm0 nm0A = AbstractC1696j80.a();
            C3091wt c3091wt = AbstractC2076mv.a;
            br = new BR(jr, C3.Z(nm0A, DU.a.e));
            do {
                if (atomicReference.compareAndSet(null, br)) {
                    C3091wt c3091wt2 = AbstractC2076mv.a;
                    C3.W(br, DU.a.e, new AR(br, null), 2);
                    break loop0;
                }
            } while (atomicReference.get() == null);
        }
        C3.W(br, null, new C2639sU(this, null), 3);
        C0681Xm c0681Xm = new C0681Xm(41216038, new BU(this, i), true);
        ViewGroup.LayoutParams layoutParams = AbstractC0391Nm.a;
        View childAt = ((ViewGroup) getWindow().getDecorView().findViewById(R.id.content)).getChildAt(0);
        C1452go c1452go = childAt instanceof C1452go ? (C1452go) childAt : null;
        if (c1452go != null) {
            c1452go.setParentCompositionContext(null);
            c1452go.setContent(c0681Xm);
            return;
        }
        C1452go c1452go2 = new C1452go(this);
        c1452go2.setParentCompositionContext(null);
        c1452go2.setContent(c0681Xm);
        View decorView2 = getWindow().getDecorView();
        if (AbstractC1594i70.l(decorView2) == null) {
            AbstractC1594i70.o(decorView2, this);
        }
        if (H70.b(decorView2) == null) {
            decorView2.setTag(2131230935, this);
        }
        if (G70.h(decorView2) == null) {
            G70.q(decorView2, this);
        }
        setContentView(c1452go2, AbstractC0391Nm.a);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        super.onDestroy();
        C0786aI c0786aI = this.f0;
        if (c0786aI != null) {
            c0786aI.b = null;
        }
    }

    public final void p(Bundle bundle) {
        super.onCreate(bundle);
        if (getApplication() instanceof NH) {
            C1581i1 c1581i1 = (C1581i1) n().d;
            AbstractActivityC0362Mm abstractActivityC0362Mm = c1581i1.c;
            Ut0 ut0 = new Ut0(abstractActivityC0362Mm.h(), new F1((AbstractActivityC0362Mm) c1581i1.d, 0), abstractActivityC0362Mm.f());
            C0447Pk c0447PkA = AbstractC2139nb0.a(H1.class);
            String strB = c0447PkA.b();
            if (strB == null) {
                throw new IllegalArgumentException("Local and anonymous classes can not be ViewModels");
            }
            C0786aI c0786aI = ((H1) ut0.f(c0447PkA, "androidx.lifecycle.ViewModelProvider.DefaultKey:".concat(strB))).c;
            this.f0 = c0786aI;
            if (((YW) c0786aI.b) == null) {
                c0786aI.b = f();
            }
        }
    }
}
