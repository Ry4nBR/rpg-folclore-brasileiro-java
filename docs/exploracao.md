# Manutenção da exploração

Os caminhos das imagens nos catálogos são relativos à raiz dos recursos do JAR. No código-fonte, essa raiz é `src/main/resources/`.

## Mapas, colisão e portais

As definições ficam em `exploracao/mapas/`. Cada arquivo informa `id`, `imagem`, `colunas`, `linhas` e `tile`. Os quatro mapas usam 20 colunas por 15 linhas de 48 pixels, em um espaço lógico de 960 × 720. As imagens atuais em `mapas/` medem 5792 × 4344 e preservam a proporção 4:3. São duas ampliações sucessivas de 2× em cada dimensão por duplicação exata de pixels, sem suavização (4× sobre os arquivos originais). A janela continua em 960 × 540. O tamanho aparente do cenário é controlado pela câmera, independentemente da resolução do PNG. Use coordenadas lógicas para configurar portais, regiões, NPCs e colisão.

| Chave | Formato e efeito |
| --- | --- |
| `inicio.coluna`, `inicio.linha`, `inicio.direcao` | Coluna e linha a partir de zero, com a direção inicial. A posição é o centro do tile |
| `arena` | Índice de encontro do mapa, com `0` para Fogo, `1` para Planta e `2` para Água |
| `recuperacao` | `x,y,direcao`. Posição de retorno após derrota, configurada na Clareira |
| `colisao.linha.N` | 20 caracteres por linha, com `.` para piso e `#` para bloqueio |
| `colisao.caminho.N` | `x1,y1,x2,y2,x3,y3,...`. Poligono de piso em coordenadas logicas, aplicado sobre a grade antes dos ajustes. Caminhos podem se unir ou se sobrepor e exigem uma mascara base |
| `colisao.ajuste.N` | `coluna,linha,x,y,largura,altura,estado`. Retângulo local dentro do tile que substitui o estado da máscara. Os retângulos dentro de um mesmo tile devem ficar separados |
| `regiao.ID` | `tipo,x,y,largura,altura`. Região do tipo `PORTAL` ou `NPC`. As regiões devem ficar separadas e ter aproximação pelo piso. A área dos portais é sólida |
| `portal.ID` | `regiao,destino,chegadaX,chegadaY,direcao`. A chegada deve estar em piso livre, fora das regiões de interação |

Por exemplo, `portal.clareira_fogo=clareira_fogo,arena_fogo,456,552,NORTE` usa a região da trilha de cinzas e posiciona os pés do avatar em `(456,552)` na Arena do Fogo. A interação com o portal da Planta fica no fim da trilha, antes do brejo. O deslocamento é cardinal e a colisão usa um retângulo de 12 × 8 pixels lógicos centrado nos pés.

## Sprites, retratos e fundos

Os sprites de batalha são PNG estáticos em `sprites/`, com nomes `ID_sprite.png`. A Iara usa `iara.png`. Os retratos seguem `retratos/ID_portrait.png`. Os efeitos de golpes ficam em `efeitos/`.

As folhas de caminhada ficam em `sprites_movimentacao/` e são configuradas em `exploracao/sprites.properties`. Declare `.imagem` e `.colunas` para cada ID. A primeira coluna é a pose de repouso, e as demais formam o ciclo de caminhada. As quatro linhas seguem Sul, Oeste, Leste e Norte por padrão. Uma chave como `caipora.linha.LESTE` altera a ordem para aquele personagem. As listas opcionais `.limitesX` e `.limitesY` definem as bordas dos recortes em pixels do PNG original, incluindo a primeira e a última borda. Os quadros são preparados em 48 × 48, preservando as proporções e usando a âncora padrão `(24,44)`. A chave opcional `.passoMs` tem padrão de 125 ms. O ID `negrinho_do_pastoreio` aponta para `negrinho_do_pastoreiro_movimentacao.png`.

Em `exploracao/npcs.properties`, `pose.ID=caminho,colunas,linhas,quadroMs,ancoraX,ancoraY,multiplicadorEscala` aponta para uma folha em `spritesheet/`. A animação percorre as linhas da esquerda para a direita e usa a mesma âncora de pés em todos os quadros. Para mover o NPC pelo cenário, edite `npc.ID=x,y,DIRECAO,regiao,indiceEncontro` e `regiao.ID` no mapa. O índice `-1` atende à Cuca. Nas arenas, `0` é o encontro à esquerda, `1` o da direita e `2` o chefe ao norte.

Os PNG de `mapas/` são os pisos exploráveis. Os fundos de batalha ficam em `fundos/`, com um arquivo temático por arena. A Cuca usa `fundos/menu_clareira.png`.

## Loja, saque e dificuldade

| Arquivo | Formato |
| --- | --- |
| `itens/pocoes.properties` | `ID=tipo\|nome\|percentual\|preço`, com `CURA`, `ATAQUE`, `DEFESA` ou `REANIMACAO` |
| `itens/amuletos.properties` | `ID=EQUIPAVEL\|nome\|efeito\|percentual\|descrição` |
| `itens/itens_por_oponente.properties` | `oponente=item:peso,item:peso`. A chance de um item é seu peso dividido pela soma da lista do oponente |
| `progressao/dificuldades.properties` | `modo.recompensa` multiplica as 20 moedas de base. `modo.bonusInimigo` aumenta em percentual os PV máximos, o Ataque e a Defesa do inimigo |

Os modos `facil`, `medio` e `dificil` usam multiplicadores de recompensa 1, 2 e 3, com aumentos de atributos inimigos de 0%, 25% e 50%. Cada vitória concede moedas e faz um sorteio de item. Nas tabelas atuais, cada oponente tem um amuleto com peso 1 em 101.

Aplicar uma poção em combate gasta a vez. Ataque vale pelos próximos três golpes ofensivos válidos do alvo. Defesa reduz o dano inimigo até o fim da luta e preserva o dano mínimo. Reaplicar um tipo substitui seu efeito. Cura e reanimação também podem ser usadas fora do combate com um alvo elegível.

## Níveis e amuletos

O XP acumulado para chegar ao nível `N` é `5 × N × (N - 1)`. O teto é nível 15, com 1.050 XP. As vitórias que avançam a arena concedem XP ao aliado que deu o golpe final. Os pontos de status para melhorias manuais têm saldo próprio.

| Amuleto | Efeito |
| --- | --- |
| Uirapuru | Concede ao portador da equipe ativa 50% do XP recebido por outro aliado pelo golpe final |
| Tatu | Deixa o portador com 1 PV e recupera mais 20% dos PV máximos, arredondados para baixo. A carga é individual por batalha, inclusive após reanimação |
| Onça | Aumenta o Ataque em 10%. Soma o percentual da poção antes do arredondamento |
| Jurema | Cura 20% do dano efetivamente causado pelo ataque, arredondado para baixo e limitado pelos PV máximos |
| Figa | Dá ao portador que desferiu o golpe final 50% de chance de ganhar uma segunda unidade do item sorteado |

## Save

O formato atual grava `versao_save=2`, `avatar`, `elenco.ids`, `equipe.ids` e `equipe.titular`. O prefixo `aliado.ID.` agrupa o estado do personagem, incluindo `xp_nivel`, `xp` e o ID do `amuleto` equipado quando houver. `item.ID`, `moedas`, `pontos_de_status` e `ginasios_vencidos` registram o inventário e o progresso geral.

Cada arena grava `arena.i.dificuldade` e `arena.i.fase.facil`, `arena.i.fase.medio` e `arena.i.fase.dificil`. **Continuar** reaparece na Clareira e usa a fase salva para a próxima visita à arena. A leitura do v1 conserva o progresso e os atributos existentes e usa os padrões do jogo para os campos adicionados. O próximo save bem-sucedido grava a versão 2.

## Como verificar uma edição

```sh
mvn test
mvn -Dfolclore.exploracao.debug=true compile exec:java
```

A partir da Clareira, vá até a área alterada. A sobreposição de depuração mostra grade, bloqueios, regiões de interação, posição e área dos pés. Ao editar um portal, confira o acesso e a posição de chegada. Ao editar uma pose, observe o alinhamento dos pés com a região e a ordem de desenho quando o avatar passa perto.

`mvn test` gera prévias e sobreposições em `target/verificacoes-exploracao/`. Consulte os casos V1 a V5 para mapas e sprites, V9 para migração e V11 a V17 para progressão, loja e amuletos. [Resultados da validação](validacao-exploracao.md)

## Clareira com cruzamento de pedra

A arte `mapas/clareira_inicial.png` usa a cruz de pedra entre quatro canteiros. Os caminhos configurados liberam a cruz, a margem sul do lago, as trilhas das duas cabanas superiores, a ponte de vitorias-regias e a curva ate a casa inferior. Canteiros, mata, agua fora da ponte e a fogueira do patio bloqueiam os pes.

O portal vermelho leva a Fogo, o verde a Planta e o azul a Agua, com as regras de desbloqueio da campanha. Os retornos chegam antes de cada portal, fora das regioes de interacao. A Cuca fica nos degraus da casa inferior; aproxime-se pelo patio e pressione E para iniciar a conversa.

Ao interagir com a Cuca, ela oferece ajuda em uma conversa com retrato à esquerda. Escolha **Sim** para entrar no menu ou **Não** para encerrar a conversa e continuar no mapa. Setas ou W/A/S/D escolhem a resposta, Enter confirma e Esc encerra. Também é possível clicar nos botões. A caminhada fica suspensa durante a conversa.

No menu, o painel inferior mantém o retrato da Cuca e explica a opção selecionada pelas setas ou pelo mouse. **Curar ferimentos** restaura gratuitamente todos os PV dos integrantes da equipe ativa, incluindo os nocauteados, e salva o progresso. A cura preserva os usos dos golpes. Se o salvamento falhar, a cura continua aplicada e o painel avisa para tentar salvar novamente. **Voltar** ou Esc retorna à exploração.

`ConversaDaCucaVerificacao` verifica as respostas por teclado e mouse, a suspensão da caminhada, as explicações das opções, a cura dos seis integrantes, o salvamento e a falha de gravação. As prévias `conversa-cuca.png`, `cuca-ajuda-*.png` e `cuca-ferimentos-curados.png` são geradas em `target/verificacoes-exploracao/`.

## Tamanho dos personagens e árvores de Fogo

A chave `escala` em `src/main/resources/exploracao/sprites.properties` controla o tamanho visual dos avatares e NPCs na exploração. O valor atual é `2.5` e o jogo compensa o zoom da câmera. Cada NPC também tem seu multiplicador na definição da pose. A escala precisa ser positiva e finita.

O desenho cresce a partir da âncora dos pés, preservando as posições, a velocidade de caminhada, as colisões dos pés e as regiões de interação. Os recortes e arquivos originais dos sprites permanecem com suas dimensões originais; a ampliação usa interpolação de vizinho mais próximo.

Na arena de Fogo, árvores internas em pé permitem passagem por trás, com sobreposição visual ordenada pela base. Os três troncos caídos bloqueiam a passagem. Labaredas, pedras, bordas e pés dos NPCs mantêm seus bloqueios. `ColisoesDosMapasVerificacao` verifica acesso por trás das árvores em pé, colisão com os troncos caídos usando o movimento do avatar e bloqueio das labaredas.

## Câmera e largura das estradas

`ConfiguracoesUi.ZOOM_MAPA` vale `3.0`. O cenário aparece três vezes maior que na vista do mapa inteiro, e a câmera acompanha o jogador sem ultrapassar as bordas. Os personagens usam escala `2.5`, independente do zoom. A estrada central de 40 unidades lógicas aparece com 90 pixels de largura. Trechos de ponte e curvas podem ser mais estreitos.

A caminhada compensa o zoom para preservar a velocidade aparente na tela. Colisões, NPCs e portais continuam nas coordenadas do mundo; a grade de depuração acompanha a câmera. Avisos e confirmações permanecem dentro da janela. A câmera se reposiciona ao viajar pelos portais e ao voltar da casa da Cuca.

`CameraDoMapaVerificacao` confere as bordas, a centralização, a conversão entre tela e mundo, o tamanho renderizado dos avatares e NPCs e a largura da estrada no zoom atual. `mvn test` gera as prévias com a câmera em `target/verificacoes-exploracao/`.


## Minimapa e profundidade na arena de Fogo

O minimapa fica no canto superior direito, com o jogador em ciano, inimigos em vermelho e numerados pela ordem dos encontros, desafios vencidos em cinza, portais em roxo e a Cuca em verde. O retângulo branco mostra o enquadramento da câmera. A miniatura do terreno é criada uma vez ao entrar no mapa; os marcadores acompanham o movimento e as vitórias.

`exploracao/primeiro-plano/arena_fogo.properties` descreve as três árvores em pé: cada linha informa a profundidade da base e o contorno poligonal em coordenadas lógicas. Os recortes usam a própria imagem do mapa. Acima da base, o personagem é desenhado por trás; abaixo dela, aparece pela frente. Os troncos caídos horizontais usam a máscara de colisão da arena.

`MiniMapaEPrimeiroPlanoVerificacao` confere as posições dos inimigos e do jogador no minimapa, o marcador de vitória e os pixels de sobreposição das três árvores, pela frente e por trás. As prévias `fogo-minimapa*.png` e `fogo-arvore-*.png` ficam em `target/verificacoes-exploracao/`.

## Aproximação, colisão e corrida

Os seis portais têm a região `PORTAL` inteira bloqueada. Os dez NPCs usam uma base sólida de 22 × 10 unidades lógicas, alinhada aos pés; o desenho da cabeça pode sobrepor o cenário, conforme a profundidade. O avatar mantém seus pés de 12 × 8. O catálogo valida que há piso para chegar perto dos alvos e que as chegadas dos portais permanecem livres.

`InteracaoPorProximidade` escolhe um único alvo a até 18 unidades lógicas da região de interação ou da base do NPC, usando distância real inclusive nas diagonais. O alvo mais próximo recebe o balão **[E] Conversar** ou **[E] Viajar**. A tecla E e a confirmação do teleporte usam o mesmo alcance. O balão some ao se afastar, abrir confirmação, conversar ou entrar em menus. Não é preciso entrar na área sólida.

Segurar Shift com WASD ou setas duplica a velocidade e a cadência dos passos. Soltar Shift restaura a caminhada. Perder foco, sair da tela ou abrir uma confirmação limpa a corrida; após uma confirmação é preciso soltar e pressionar Shift novamente. O deslocamento continua subdividido em passos de no máximo um pixel lógico para impedir atravessar NPCs, portais e troncos ao correr.

`CorridaVerificacao` verifica a velocidade 2× nas quatro direções. `ProximidadeEColisaoVerificacao` verifica os 16 alvos, suas barreiras durante a corrida, a escolha do alvo, a repetição da tecla E e os limites dos balões. As prévias `dica-e-cuca.png`, `dica-e-portal.png` e `dica-e-confirmacao.png` ficam em `target/verificacoes-exploracao/`.
