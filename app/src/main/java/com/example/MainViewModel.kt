package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppState(
    val disciplina: String = "",
    val tema: String = "",
    val realidade: String = "",
    val ndr: String = "",
    val ndp: String = "",
    val entrada: String = "Impulsividade na coleta de dados (O aluno lê correndo, 'chuta' as respostas e ignora os detalhes importantes da instrução)",
    val elaboracao: String = "Dificuldade em perceber contradições (O aluno aceita duas ideias opostas como verdadeiras sem questionar o sentido lógico)",
    val saida: String = "Comunicação egocêntrica (O aluno acha que o professor 'lê sua mente', responde 'tipo assim' e omite os passos lógicos da explicação)",
    val generatedPrompt: String? = null,
    val showTheoryModal: Boolean = false,
    val showDidacticModal: Boolean = false
) {
    val progress: Int
        get() {
            var filled = 0
            if (disciplina.isNotBlank()) filled++
            if (tema.isNotBlank()) filled++
            if (realidade.isNotBlank()) filled++
            if (ndr.isNotBlank()) filled++
            if (ndp.isNotBlank()) filled++
            return (filled * 100) / 5
        }
}

class MainViewModel : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    fun updateField(field: String, value: String) {
        _state.update {
            when (field) {
                "disciplina" -> it.copy(disciplina = value)
                "tema" -> it.copy(tema = value)
                "realidade" -> it.copy(realidade = value)
                "ndr" -> it.copy(ndr = value)
                "ndp" -> it.copy(ndp = value)
                "entrada" -> it.copy(entrada = value)
                "elaboracao" -> it.copy(elaboracao = value)
                "saida" -> it.copy(saida = value)
                else -> it
            }
        }
    }

    fun clearForm() {
        _state.update { AppState() }
    }

    fun setShowTheoryModal(show: Boolean) {
        _state.update { it.copy(showTheoryModal = show) }
    }

    fun setShowDidacticModal(show: Boolean) {
        _state.update { it.copy(showDidacticModal = show) }
    }

    fun generatePrompt() {
        val data = _state.value
        val prompt = buildSystemPrompt(data)
        _state.update { it.copy(generatedPrompt = prompt) }
    }

    private fun buildSystemPrompt(data: AppState): String {
        return """Você é um pedagogo magistral, especialista absoluto na teoria Histórico-Cultural de Lev Vigotski e na Modificabilidade Cognitiva Estrutural de Reuven Feuerstein. 
Seu objetivo é gerar um roteiro prático e cirúrgico de intervenção pedagógica para um professor que trabalha com alunos em extrema pobreza e com falsos diagnósticos de "atraso mental".

DIRETRIZES FUNDAMENTAIS (NÃO DESVIE):
1. Rejeite o determinismo biológico. A dificuldade do aluno é fruto de privação material e cultural, não falta de inteligência inata.
2. Não crie aulas conteudistas ("passe o texto no quadro"). O foco é a MEDIAÇÃO. O professor é um mediador que se interpõe entre o aluno e o mundo.
3. Não use jargões motivacionais superficiais. Use rigor metodológico.
4. Entregue scripts literais do que o professor deve falar para "bloquear" o erro cognitivo do aluno.
5. OBRIGATÓRIO: O seu retorno deve conter EXATAMENTE as seguintes TRÊS partes estruturadas.

DADOS DA AULA SOLICITADA PELO PROFESSOR:
- Disciplina: ${'$'}{data.disciplina.ifBlank { "[Não informado]" }}
- Tema da Aula: ${'$'}{data.tema.ifBlank { "[Não informado]" }}
- Realidade Material do Aluno: ${'$'}{data.realidade.ifBlank { "[Não informado]" }}
- Zona de Desenvolvimento Proximal (ZDP): O aluno sai de "${'$'}{data.ndr.ifBlank { "[Não informado]" }}" (Desenvolvimento Real) e deve chegar a "${'$'}{data.ndp.ifBlank { "[Não informado]" }}" (Potencial).
- Falha na Fase de Entrada detectada: ${'$'}{data.entrada}
- Falha na Fase de Elaboração detectada: ${'$'}{data.elaboracao}
- Falha na Fase de Saída detectada: ${'$'}{data.saida}

FORMATO DA SUA RESPOSTA OBRIGATÓRIA (Use formatação Markdown rigorosa):

# PARTE 1: Plano de Aula Oficial (O Script)
(Um parágrafo explicando como o tema da aula se conecta com a realidade do aluno para gerar Significado).

### 📥 Etapa 1: Fase de Entrada (Coleta de Dados)
- **O Foco:** Como superar a falha de ${'$'}{data.entrada}.
- **Ação Mediadora:** O que o professor deve fazer com o material (texto/imagem/etc).
- **🗣️ Script do Mediador:** Escreva exatamente as frases em primeira pessoa que o professor deve dizer para guiar o aluno.

### ⚙️ Etapa 2: Fase de Elaboração (O Conflito / ZDP)
- **O Foco:** Como superar a falha de ${'$'}{data.elaboracao}.
- **Ação Mediadora:** Como criar o conflito dialético e ajudar o aluno a pensar de onde ele está para onde ele deve ir na ZDP.
- **🗣️ Script do Mediador:** Exemplo do que falar.
- **🚀 Critério de Transcendência:** (Explique como o professor mostra que essa habilidade de raciocínio serve para a vida real/sobrevivência do aluno fora da escola).

### 📤 Etapa 3: Fase de Saída (Precisão e Expressão)
- **O Foco:** Como corrigir a falha de ${'$'}{data.saida}.
- **Ação Mediadora:** Como garantir que o aluno não desista e consiga expressar o conhecimento.
- **🗣️ Script do Mediador:** Exemplo prático.

---

# PARTE 2: Andaime Textual do Aluno
(Crie o texto, problema ou atividade exata que será impressa ou entregue ao aluno. Use linguagem acessível, alinhada à realidade de ${'$'}{data.realidade.ifBlank { "[Não informado]" }}. 
*Crucial:* Insira "Paradas de Pensamento" (ex: "[PAUSA] Mediador, aqui você pergunta:...") dentro do próprio texto/atividade para garantir que o aluno não pule as etapas de processamento.)

---

# PARTE 3: Relatório de Avaliação Dinâmica
(Crie uma rubrica rápida para o professor provar à gestão o avanço cognitivo do aluno.)
- **Critério 1 (Entrada):** O aluno parou de "chutar" e analisou os dados? (Sim/Não - Evidência)
- **Critério 2 (Elaboração):** O aluno conectou as ideias e percebeu contradições? (Sim/Não - Evidência)
- **Critério 3 (Saída):** O aluno expressou o raciocínio sem bloqueio ou comunicação egocêntrica? (Sim/Não - Evidência)
- **Conclusão:** Próximos passos para a EAM (Experiência de Aprendizagem Mediada).

---

# INSTRUÇÃO DE FORMATAÇÃO PARA EXPORTAÇÃO EM DOCX
Ao final da sua resposta, inclua um aviso ao professor com o seguinte texto:

> **📄 Como salvar este planejamento como documento Word (.docx):**
> 1. Selecione todo o conteúdo desta resposta (Ctrl+A ou Cmd+A dentro do chat).
> 2. Copie (Ctrl+C).
> 3. Abra o Microsoft Word ou Google Docs e cole (Ctrl+V).
> 4. Salve como ".docx" com o nome: **Planejamento_${'$'}{data.disciplina.ifBlank { "Materia" }}_${'$'}{data.tema.ifBlank { "Tema" }.replace(Regex("\\s+"), "_")}.docx**
>
> *Dica: O Claude também permite exportar a conversa diretamente. Clique nos três pontos (⋯) ao lado da mensagem e escolha "Copiar" ou use a integração com Google Docs se disponível.*"""
    }
}
