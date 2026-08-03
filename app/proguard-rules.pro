# EventTicketsApp — regras de R8/ProGuard para o build de release.
#
# A maior parte das bibliotecas (Firebase, Coil, Lottie, Koin, Coroutines) já traz suas
# próprias consumer-rules.pro dentro do AAR, aplicadas automaticamente pelo AGP — não é
# preciso regra manual para o funcionamento interno delas. As regras abaixo cobrem apenas o
# que é específico deste app: classes que dependem de reflexão em runtime e que o R8, olhando
# só para o bytecode, não teria como saber que são necessárias.

# ---------------------------------------------------------------------------
# Firestore: DTOs mapeados via toObject()/toObjects()/set() por reflexão (getters + construtor
# sem argumentos), nunca instanciados diretamente no código — sem keep, o R8 pode remover ou
# renomear campos que o SDK do Firestore espera encontrar pelo nome, quebrando a
# (des)serialização silenciosamente em runtime (não em tempo de compilação).
-keepclassmembers class com.eventickets.app.data.remote.firebase.dto.** {
    <init>();
    <fields>;
}
-keep class com.eventickets.app.data.remote.firebase.dto.** { *; }

# ---------------------------------------------------------------------------
# Kotlinx Serialization: DTOs do payload do deep link Cielo Smart (@Serializable), decodificados
# via decodeFromString<T>() — o serializer gerado pelo plugin é resolvido em runtime através do
# Companion, então precisa sobreviver ao shrink. Regra recomendada pela documentação oficial do
# kotlinx.serialization, restrita ao pacote dessas DTOs.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclasseswithmembers class com.eventickets.app.data.payment.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class com.eventickets.app.data.payment.dto.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.eventickets.app.data.payment.dto.**$$serializer { *; }
