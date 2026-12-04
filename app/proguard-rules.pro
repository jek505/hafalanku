# Aturan ProGuard / R8 untuk build rilis HafalanKu v1.0.0

-keep class com.hafalanku.app.data.model.** { *; }

-keepclassmembers enum com.hafalanku.app.data.model.StatusKelancaran {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.hafalanku.app.data.model.KategoriJadwal {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keep class com.hafalanku.app.notifikasi.PengingatWorker { *; }

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
