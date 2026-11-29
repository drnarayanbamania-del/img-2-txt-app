package com.handwritingtotext.aitricker;

import android.app.Application;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;
import com.google.firebase.auth.FirebaseAuth;
import defpackage.AbstractC3230yB;
import defpackage.C0884bD0;
import defpackage.C1289f9;
import defpackage.C2313pB;
import defpackage.C3025wA0;
import defpackage.InterfaceC2832uJ;
import defpackage.NH;
import defpackage.PZ;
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
public class HandwritingApp extends Application implements NH {
    public boolean a = false;
    public final C1289f9 b = new C1289f9(new PZ(this));

    public final void a() {
        if (!this.a) {
            this.a = true;
            ((InterfaceC2832uJ) this.b.c()).getClass();
        }
        super.onCreate();
    }

    @Override // defpackage.NH
    public final Object c() {
        return this.b.c();
    }

    @Override // android.app.Application
    public final void onCreate() {
        a();
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance());
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        AbstractC3230yB abstractC3230yB = firebaseAuth.f;
        if (abstractC3230yB == null) {
            if (abstractC3230yB == null || !abstractC3230yB.c()) {
                firebaseAuth.e.zza(firebaseAuth.a, new C2313pB(firebaseAuth), firebaseAuth.i);
            } else {
                C3025wA0 c3025wA0 = (C3025wA0) firebaseAuth.f;
                c3025wA0.U = false;
                Tasks.forResult(new C0884bD0(c3025wA0));
            }
        }
    }
}
