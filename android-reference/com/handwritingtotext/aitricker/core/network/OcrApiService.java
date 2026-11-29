package com.handwritingtotext.aitricker.core.network;

import com.handwritingtotext.aitricker.core.network.model.BatchScanRequest;
import com.handwritingtotext.aitricker.core.network.model.BatchScanResponse;
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateRequest;
import com.handwritingtotext.aitricker.core.network.model.FlipBookCreateResponse;
import com.handwritingtotext.aitricker.core.network.model.OcrRequest;
import com.handwritingtotext.aitricker.core.network.model.OcrResponse;
import com.handwritingtotext.aitricker.core.network.model.OcrStatusRequest;
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse;
import com.handwritingtotext.aitricker.core.network.model.PdfExportRequest;
import com.handwritingtotext.aitricker.core.network.model.PdfExportResponse;
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseRequest;
import com.handwritingtotext.aitricker.core.network.model.VerifyPurchaseResponse;
import defpackage.InterfaceC0441Pe;
import defpackage.InterfaceC0539Sp;
import defpackage.InterfaceC1992m30;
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
public interface OcrApiService {
    @InterfaceC1992m30("batchScan")
    Object batchScan(@InterfaceC0441Pe BatchScanRequest batchScanRequest, InterfaceC0539Sp<? super BatchScanResponse> interfaceC0539Sp);

    @InterfaceC1992m30("flipBookCreate")
    Object flipBookCreate(@InterfaceC0441Pe FlipBookCreateRequest flipBookCreateRequest, InterfaceC0539Sp<? super FlipBookCreateResponse> interfaceC0539Sp);

    @InterfaceC1992m30("ocrScan")
    Object ocrScan(@InterfaceC0441Pe OcrRequest ocrRequest, InterfaceC0539Sp<? super OcrResponse> interfaceC0539Sp);

    @InterfaceC1992m30("ocrStatus")
    Object ocrStatus(@InterfaceC0441Pe OcrStatusRequest ocrStatusRequest, InterfaceC0539Sp<? super OcrStatusResponse> interfaceC0539Sp);

    @InterfaceC1992m30("pdfExport")
    Object pdfExport(@InterfaceC0441Pe PdfExportRequest pdfExportRequest, InterfaceC0539Sp<? super PdfExportResponse> interfaceC0539Sp);

    @InterfaceC1992m30("verifyPurchase")
    Object verifyPurchase(@InterfaceC0441Pe VerifyPurchaseRequest verifyPurchaseRequest, InterfaceC0539Sp<? super VerifyPurchaseResponse> interfaceC0539Sp);
}
