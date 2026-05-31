package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Slate50
                ) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

val entradaOptions = listOf(
    "Impulsividade na coleta de dados (O aluno lê correndo, 'chuta' as respostas e ignora os detalhes importantes da instrução)" to "Impulsividade: Lê correndo, 'chuta' respostas e ignora a instrução.",
    "Percepção episódica da realidade (O aluno vê as informações soltas, fragmentadas, sem conseguir ligar o que veio antes e o que vem depois)" to "Visão Fragmentada: Vê os fatos soltos, não percebe começo, meio e fim.",
    "Falta de orientação espacial/temporal (O aluno não consegue se localizar no contexto da época histórica ou do lugar geográfico)" to "Desorientação: Fica totalmente perdido no tempo (época) ou espaço (lugar)."
)

val elaboracaoOptions = listOf(
    "Dificuldade em perceber contradições (O aluno aceita duas ideias opostas como verdadeiras sem questionar o sentido lógico)" to "Não percebe contradição lógicas: Aceita ideias opostas sem questionar.",
    "Incapacidade de comparar/categorizar (O aluno não consegue olhar para duas coisas e dizer o que têm em comum ou de diferente)" to "Dificuldade em comparar: Não consegue ver semelhanças, diferenças ou agrupar.",
    "Pensamento não-hipotético (O aluno não consegue prever consequências, pensar 'E se...?' ou trabalhar com ideias fora do concreto)" to "Falta de pensamento hipotético: Não consegue imaginar cenários ('E se?')."
)

val saidaOptions = listOf(
    "Comunicação egocêntrica (O aluno acha que o professor 'lê sua mente', responde 'tipo assim' e omite os passos lógicos da explicação)" to "Comunicação Egocêntrica: Responde 'tipo assim', achando que você lê a mente dele.",
    "Bloqueio e desistência (O aluno trava no primeiro erro, apaga tudo violentamente ou diz 'não sei' por medo de arriscar)" to "Bloqueio e Desistência: Trava no primeiro erro e desiste logo de cara.",
    "Vocabulário inadequado/impreciso (Faltam palavras adequadas para a disciplina, ele substitui conceitos por 'aquele negócio' ou 'bagulho')" to "Vocabulário Impreciso: Substitui os nomes corretos por 'aquele negócio' ou 'bagulho'."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: MainViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    if (state.showTheoryModal) {
        TheoryModal(onDismiss = { viewModel.setShowTheoryModal(false) })
    }
    if (state.showDidacticModal) {
        DidacticModal(onDismiss = { viewModel.setShowDidacticModal(false) })
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HeaderSection() }
        item { ProgressSection(state.progress) }
        item { TheoryGuideButtons(viewModel) }
        item { BlocoContextoMaterialidade(state, viewModel) }
        item { BlocoZDP(state, viewModel) }
        item { BlocoFocoMediacao(state, viewModel) }
        item { ActionsSection(viewModel) }
        if (state.generatedPrompt != null) {
            item { ResultSection(state.generatedPrompt!!) }
        }
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
fun HeaderSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = BrandLight,
                shape = CircleShape,
                border = borderStroke(1.dp, BrandLight)
            ) {
                Text(
                    text = "PLANEJAMENTO ATIVO",
                    color = Brand,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = Blue50,
                shape = CircleShape,
                border = borderStroke(1.dp, Blue100)
            ) {
                Text(
                    text = "DOCX",
                    color = Blue600,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Criar Intervenção Mediada",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Slate800
        )
        Text(
            text = "Preencha os dados estruturais para gerar o script do professor.",
            fontSize = 14.sp,
            color = Slate500
        )
    }
}

fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) = androidx.compose.foundation.BorderStroke(width, color)

@Composable
fun ProgressSection(progress: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Slate100),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PREENCHIMENTO", fontSize = 12.sp, color = Slate500, fontWeight = FontWeight.SemiBold)
                Text("${progress}%", fontSize = 12.sp, color = Brand, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = Brand,
                trackColor = Slate300,
            )
        }
    }
}

@Composable
fun TheoryGuideButtons(viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { viewModel.setShowTheoryModal(true) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BrandLight, contentColor = Slate800),
            shape = CircleShape
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Por que isso funciona?", fontWeight = FontWeight.Medium)
        }
        Button(
            onClick = { viewModel.setShowDidacticModal(true) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald100, contentColor = Slate800),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Resumo Teórico Didático", fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocoContextoMaterialidade(state: AppState, viewModel: MainViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BrandLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Brand, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.padding(4.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Contexto & Materialidade", fontWeight = FontWeight.SemiBold, color = Slate800, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.disciplina,
                    onValueChange = { viewModel.updateField("disciplina", it) },
                    label = { Text("Disciplina") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = state.tema,
                    onValueChange = { viewModel.updateField("tema", it) },
                    label = { Text("Tema") },
                    modifier = Modifier.weight(2f),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            val context = LocalContext.current
            val speechLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val data = result.data
                    val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    val spokenText = results?.get(0) ?: ""
                    val space = if (state.realidade.isNotEmpty()) " " else ""
                    viewModel.updateField("realidade", state.realidade + space + spokenText)
                }
            }

            OutlinedTextField(
                value = state.realidade,
                onValueChange = { viewModel.updateField("realidade", it) },
                label = { Text("Realidade Material do Aluno") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                trailingIcon = {
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                        }
                        try {
                            speechLauncher.launch(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Speech recognition not available", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Mic, contentDescription = "Dictate", tint = Slate400)
                    }
                }
            )
        }
    }
}

@Composable
fun BlocoZDP(state: AppState, viewModel: MainViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Slate100),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = BrandMid, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Slate800, modifier = Modifier.padding(4.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("A Ponte da Aprendizagem", fontWeight = FontWeight.SemiBold, color = Slate800, fontSize = 18.sp)
            }
            Text("A distância entre o que ele sabe e o que vai aprender hoje.", fontSize = 14.sp, color = Slate600, modifier = Modifier.padding(top=8.dp, bottom=20.dp))

            Surface(color = Slate200, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. O Ponto de Partida", fontWeight = FontWeight.Bold, color = Slate800)
                    Text("O que ele já consegue fazer sozinho?", fontSize = 12.sp, color = Slate500)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.ndr,
                        onValueChange = { viewModel.updateField("ndr", it) },
                        placeholder = { Text("Ex: Calcula troco, mas erra no papel.") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Surface(color = Emerald100, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("2. A Linha de Chegada", fontWeight = FontWeight.Bold, color = Emerald600)
                    Text("O que ele fará COM a sua ajuda hoje?", fontSize = 12.sp, color = Emerald500)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.ndp,
                        onValueChange = { viewModel.updateField("ndp", it) },
                        placeholder = { Text("Ex: Resolver equação 1º grau.") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocoFocoMediacao(state: AppState, viewModel: MainViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Amber50),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Amber500, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = Amber50, modifier = Modifier.padding(4.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("O Foco da Mediação", fontWeight = FontWeight.SemiBold, color = Amber600, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))

            DropdownSelector(
                label = "1. A Entrada (Recebendo os dados)",
                options = entradaOptions,
                selectedValue = state.entrada,
                onValueChange = { viewModel.updateField("entrada", it) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownSelector(
                label = "2. A Elaboração (Processando)",
                options = elaboracaoOptions,
                selectedValue = state.elaboracao,
                onValueChange = { viewModel.updateField("elaboracao", it) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownSelector(
                label = "3. A Saída (Expressando)",
                options = saidaOptions,
                selectedValue = state.saida,
                onValueChange = { viewModel.updateField("saida", it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<Pair<String, String>>,
    selectedValue: String,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displayValue = options.find { it.first == selectedValue }?.second ?: selectedValue

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontWeight = FontWeight.Bold) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.second) },
                    onClick = {
                        onValueChange(option.first)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ActionsSection(viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { viewModel.generatePrompt() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White),
            shape = CircleShape
        ) {
            Text("Gerar Super Prompt", fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        TextButton(
            onClick = { viewModel.clearForm() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = Slate500)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Limpar Formulário")
        }
    }
}

@Composable
fun ResultSection(promptText: String) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Emerald100,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Emerald600, modifier = Modifier.padding(12.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Super Prompt gerado!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate800)
                    Text("Copie o texto para sua IA.", fontSize = 12.sp, color = Slate500)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = promptText,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 300.dp)
                    .background(Slate50),
                shape = RoundedCornerShape(16.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(promptText))
                    Toast.makeText(context, "Prompt copiado!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Slate100, contentColor = Slate800),
                shape = CircleShape
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copiar Prompt", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun TheoryModal(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Por que esse planejamento funciona?", fontWeight = FontWeight.Bold, color = Slate800)
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text("Seus alunos da escola pública não têm deficiência intelectual; eles têm uma história de privação de estímulos. Veja como nosso motor reverte isso.", color = Slate600)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Blue50)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("O Mapa: Lev Vigotski", fontWeight = FontWeight.Bold, color = Slate800, fontSize = 16.sp)
                            Text("Para Vigotski, a inteligência não nasce com a gente, ela é construída de fora para dentro. O menino pobre não tem atraso, ele apenas não teve acesso às ferramentas culturais...", color = Slate600, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
                            Text("A Zona de Desenvolvimento Proximal (ZDP)", fontWeight = FontWeight.Bold, color = Blue700, fontSize = 14.sp)
                            Text("É a distância entre o que o aluno faz sozinho hoje e o que ele pode fazer amanhã se você der o andaime certo.", color = Slate600, fontSize = 12.sp)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Amber50)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("O Bisturi: Reuven Feuerstein", fontWeight = FontWeight.Bold, color = Slate800, fontSize = 16.sp)
                            Text("Feuerstein trabalhou com sobreviventes do Holocausto e provou: o cérebro pode ser modificado estruturalmente em qualquer idade...", color = Slate600, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
                            Text("Experiência de Aprendizagem Mediada", fontWeight = FontWeight.Bold, color = Amber600, fontSize = 14.sp)
                            Text("O professor não é expositor de conteúdo. Ele é o Mediador que se interpõe entre o aluno e o mundo.", color = Slate600, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
fun DidacticModal(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("As Teorias na Prática", fontWeight = FontWeight.Bold, color = Slate800)
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text("Um resumo simples e direto do que Vigotski e Feuerstein quiseram dizer para o dia a dia da sala de aula real.", color = Slate600)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Blue50)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Lev Vigotski e a 'Ponte'", fontWeight = FontWeight.Bold, color = Slate800, fontSize = 16.sp)
                            Text("A ideia central: Ninguém nasce inteligente ou burro. A inteligência é construída de fora para dentro...", color = Slate600, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Amber50)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Reuven Feuerstein e o 'Filtro'", fontWeight = FontWeight.Bold, color = Slate800, fontSize = 16.sp)
                            Text("A ideia central: O cérebro humano é igual a um plástico maleável: pode ser modificado estruturalmente em qualquer idade...", color = Slate600, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}
