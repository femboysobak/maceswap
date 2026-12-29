-dontshrink
-dontoptimize
-dontwarn **
-ignorewarnings
-dontnote
-dontusemixedcaseclassnames
-allowaccessmodification
-repackageclasses 'dev.zoomplus'
-keepattributes InnerClasses,EnclosingMethod,Signature,Exceptions,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,AnnotationDefault

# Точка входа Fabric Loader
-keep class dev.zoomplus.ZoomMod { public void onInitializeClient(); }

# Классы миксинов должны совпадать с zoomplus.mixins.json
-keep class dev.zoomplus.mixin.** { *; }

# Переопределения методов Screen
-keepclassmembers class dev.zoomplus.OptionsScreen {
    public void extractRenderState(...);
    public boolean mouseClicked(...);
    public boolean keyPressed(...);
    public boolean isPauseScreen();
}
