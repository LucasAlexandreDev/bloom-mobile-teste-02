// Arquivo de build do projeto (nível raiz).
// Apenas declara os plugins; quem os aplica de fato é o módulo :app.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
