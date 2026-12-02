# Validação da exploração

Verificação de 2 de dezembro de 2026 com Java 17 no Windows. O Maven executou as suítes de combate e exploração com `mvn test`. Também foram conferidos `mvn package -DskipTests`, o carregamento dos recursos diretamente do JAR e as prévias em `target/verificacoes-exploracao/`.

## Resultados

| Caso | Verificação |
| --- | --- |
| V1 | Os quatro mapas foram carregados com proporção 4:3. As folhas usadas pelo jogo têm 12, 20 ou 36 quadros válidos e carregam pelo JAR. |
| V2 | Prévias dos três avatares, dos dez NPCs, da cabana e dos três fundos temáticos foram renderizadas e inspecionadas. |
| V3 | Pressão, soltura, repetição, foco e as setas e teclas W/A/S/D foram testados. Uma confirmação aberta interrompe o deslocamento. |
| V4 | Rotas cardinais pelo piso foram verificadas da chegada aos portais e aos dez NPCs. A inspeção da grade confirmou passagens de terra, labaredas e vitórias-régias. A aproximação do portal verde fica antes do brejo, no fim da trilha. |
| V5 | As seis direções passaram por Sim, Não e Esc. Portais trancados e destino com imagem indisponível preservam a origem. |
| V6 | A campanha abre Fogo, Planta e Água na ordem. A primeira conclusão de Água no Fácil exibe os créditos uma vez. |
| V7 | O menu da Cuca permite alterar equipe, evoluir status, comprar, equipar itens e alterar dificuldade. Revigoramento, poderes e save manual ficam na equipe. |
| V8 | Vitória e fuga retornam à pose de exploração. A derrota total recupera a equipe na Clareira. Revanches após a campanha pagam moedas e item. |
| V9 | Novo Jogo e Continuar passaram com arquivos isolados. O v1 rastreado foi copiado para migração. Foram verificados o round-trip do v2, a rejeição de dados inválidos e a preservação do arquivo anterior numa falha simulada. |
| V10 | Uma janela Swing isolada executou 27 encontros competitivos e uma revanche. Foram confirmados uma exibição de créditos, seis pontos de status, 12 aliados desbloqueados e saldo final de 1.130 moedas após uma compra. A janela também exercitou foco, loja, troca, cura, reanimação, amuletos e Continuar. |
| V11 | Seis ativos, bloqueio da sétima vaga, reserva, chefe como titular e avatar separado foram conferidos. |
| V12 | Passaram as dez variantes, os dois carrinhos básicos, o estoque, o gasto de turno, a cura percentual e os redutores de dano. |
| V13 | Fácil, Médio e Difícil foram completados nas três arenas. Pontos, desbloqueios, escala de atributos e retomada de fase passaram. |
| V14 | A troca voluntária gasta uma vez. O nocaute abre substituição sem reação extra, e o aliado reanimado volta ao banco. |
| V15 | O sorteio determinístico confirmou itens dos nove inimigos e drops raros. A Figa duplica somente o item e testa a chance uma vez. |
| V16 | A curva alcança nível 15 com 1.050 XP. O saldo de melhorias é separado e a barra em combate acompanha a troca. |
| V17 | Os slots foram testados na equipe e na reserva. O Uirapuru compartilha XP com portadores elegíveis, o Tatu ativa uma vez por portador a cada luta, a Onça soma o bônus à poção e a Jurema cura 20% do dano efetivo. |

O teste de janela usou eventos do painel Swing e imagens capturadas da própria janela, posicionada fora da área visível. As aproximações e os PV dos oponentes foram preparados para acelerar as 27 lutas. A conectividade completa do piso, o combate por turnos e as animações têm verificações próprias. O teste de foco usou eventos simulados.
