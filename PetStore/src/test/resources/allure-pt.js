/*
 * Traduz os rotulos da interface do relatorio Allure para portugues.
 * O Allure nao tem traducao nativa de portugues, entao este script troca
 * os textos em ingles depois que a pagina e montada.
 */
(function () {
  "use strict";

  var dicionario = {
    // Menu lateral
    "Overview": "Visão geral",
    "Categories": "Categorias",
    "Suites": "Suítes",
    "Graphs": "Gráficos",
    "Timeline": "Linha do tempo",
    "Behaviors": "Comportamentos",
    "Packages": "Pacotes",
    "Collapse": "Recolher",
    "Expand": "Expandir",

    // Pagina inicial
    "Allure Report": "Relatório Allure",
    "ALLURE REPORT": "RELATÓRIO ALLURE",
    "Environment": "Ambiente",
    "Features by stories": "Funcionalidades por histórias",
    "Trend": "Tendência",
    "Executors": "Executores",
    "test cases": "casos de teste",
    "SUITES": "SUÍTES",
    "ENVIRONMENT": "AMBIENTE",
    "FEATURES BY STORIES": "FUNCIONALIDADES POR HISTÓRIAS",
    "TREND": "TENDÊNCIA",
    "CATEGORIES": "CATEGORIAS",
    "EXECUTORS": "EXECUTORES",
    "No item selected": "Nenhum item selecionado",
    "Marks": "Marcas",
    "order": "ordem",
    "name": "nome",
    "duration": "duração",
    "status": "situação",
    "Show all": "Ver tudo",
    "Show less": "Ver menos",
    "There are no environment variables": "Não há variáveis de ambiente",
    "There is nothing to show": "Não há nada para mostrar",
    "item total": "item no total",
    "items total": "itens no total",

    // Status
    "Passed": "Aprovado",
    "Failed": "Reprovado",
    "Broken": "Com defeito",
    "Skipped": "Ignorado",
    "Unknown": "Desconhecido",
    "All": "Todos",
    "Status": "Situação",

    // Detalhes do teste
    "Duration": "Duração",
    "Severity": "Severidade",
    "Retries": "Repetições",
    "Parameters": "Parâmetros",
    "Set up": "Preparação",
    "Tear down": "Finalização",
    "Steps": "Passos",
    "Description": "Descrição",
    "Links": "Links",
    "Attachments": "Anexos",
    "Message": "Mensagem",
    "Stack trace": "Rastreamento da pilha",
    "Before": "Antes",
    "After": "Depois",
    "Suite": "Suíte",
    "Package": "Pacote",
    "Feature": "Funcionalidade",
    "Story": "História",
    "Test class": "Classe de teste",
    "Test method": "Método de teste",
    "Owner": "Responsável",
    "Tags": "Etiquetas",
    "Order": "Ordem",
    "Clear all": "Limpar tudo",
    "Search": "Buscar",
    "Export": "Exportar",
    "About": "Sobre",
    "Launch": "Execução",
    "History": "Histórico",
    "New": "Novo",
    "Remove": "Remover",
    "Close": "Fechar",
    "Loading": "Carregando"
  };

  function escapar(texto) {
    return texto.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  var chaves = Object.keys(dicionario).sort(function (a, b) {
    return b.length - a.length;
  });

  var expressao = new RegExp("\\b(" + chaves.map(escapar).join("|") + ")\\b", "g");

  var atributos = ["title", "placeholder", "aria-label"];

  function traduzirValor(texto) {
    return texto.replace(expressao, function (achado) {
      return dicionario[achado] || achado;
    });
  }

  function traduzirTexto(no) {
    var texto = no.nodeValue;
    if (!texto || !texto.trim()) {
      return;
    }
    var novo = traduzirValor(texto);
    if (novo !== texto) {
      no.nodeValue = novo;
    }
  }

  function traduzirAtributos(elemento) {
    if (!elemento || elemento.nodeType !== 1 || !elemento.getAttribute) {
      return;
    }
    for (var i = 0; i < atributos.length; i++) {
      var nome = atributos[i];
      var valor = elemento.getAttribute(nome);
      if (valor && valor.trim()) {
        var novo = traduzirValor(valor);
        if (novo !== valor) {
          elemento.setAttribute(nome, novo);
        }
      }
    }
  }

  function traduzirArvore(raiz) {
    if (!raiz) {
      return;
    }
    if (raiz.nodeType === 3) {
      traduzirTexto(raiz);
      return;
    }
    if (raiz.nodeType !== 1) {
      return;
    }
    traduzirAtributos(raiz);
    var caminhante = document.createTreeWalker(raiz, NodeFilter.SHOW_TEXT, null);
    var nos = [];
    var no;
    while ((no = caminhante.nextNode())) {
      nos.push(no);
    }
    for (var i = 0; i < nos.length; i++) {
      traduzirTexto(nos[i]);
      traduzirAtributos(nos[i].parentNode);
    }
  }

  function iniciar() {
    traduzirArvore(document.body);
    if (document.title === "Allure Report") {
      document.title = "Relatório Allure";
    }
    var observador = new MutationObserver(function (mudancas) {
      for (var i = 0; i < mudancas.length; i++) {
        var mudanca = mudancas[i];
        if (mudanca.type === "characterData") {
          traduzirTexto(mudanca.target);
          continue;
        }
        for (var j = 0; j < mudanca.addedNodes.length; j++) {
          traduzirArvore(mudanca.addedNodes[j]);
        }
      }
    });
    observador.observe(document.body, {
      childList: true,
      subtree: true,
      characterData: true
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", iniciar);
  } else {
    iniciar();
  }
})();
