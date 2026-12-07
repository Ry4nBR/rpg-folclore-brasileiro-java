# RPG do Folclore Brasileiro

Projeto acadêmico de RPG 2D com exploração em quatro mapas e batalhas por turnos. O elenco reúne personagens do folclore brasileiro. O jogo usa Java 17, Swing e Java 2D.

## Como jogar

Com o JDK 17 e o Maven disponíveis, execute na raiz do projeto:

```sh
mvn compile exec:java
```

1. Escolha **Novo Jogo**, avance o diálogo com **Enter** e selecione Saci, Lobisomem ou Negrinho do Pastoreio.
2. Na Clareira, use **WASD** ou as **setas** para andar. Siga pela trilha de cinzas à esquerda até o portal da Arena do Fogo, pressione **E** e confirme com **Enter**.
3. Na arena, aproxime-se de Mãe de Ouro no canto esquerdo, pressione **E** e confirme o desafio. Os próximos encontros ficam à direita e ao norte.

Segure **Shift** enquanto anda para correr com velocidade **2×**. Ao se aproximar de portais e NPCs, um balão indica **[E] Viajar** ou **[E] Conversar**. Pressione **E** pelo lado de fora: portais e personagens têm colisão. Nos menus de confirmação, as setas mudam a seleção, **Enter** confirma e **Esc** cancela.

Na exploração, a barra à direita reúne o minimapa, os botões **Mochila** e **Equipe** e os retratos da equipe ativa. A borda dourada indica o titular.

## Batalhas

| Tecla | Ação |
| --- | --- |
| **A**, depois **1** a **4** | Abrir e escolher um golpe |
| **M** | Abrir a mochila. Aplicar uma poção consome a vez |
| **S** | Consultar o status do adversário |
| **T**, depois o número do aliado | Trocar o combatente |
| **F** | Fugir quando a batalha permite |
| **Enter** | Avançar diálogos e telas de resultado |

| Arena | Esquerda | Direita | Chefe ao norte |
| --- | --- | --- | --- |
| Fogo | Mãe de Ouro | Batatão | Mula sem Cabeça |
| Planta | Curupira | Caipora | Capelobo |
| Água | Iara | Boto-cor-de-rosa | Honorato |

Cada vitória rende moedas e um item sorteado entre os saques do oponente. O Fácil paga 20 moedas por batalha, o Médio paga 40 e o Difícil paga 60. Concluir o Fácil de uma arena libera seus três adversários para a reserva e abre o Médio. Concluir o Médio abre o Difícil. A primeira conclusão de cada dificuldade concede pontos de status.

Após os créditos, as dificuldades concluídas permitem revanches que rendem moedas e itens. Se a equipe inteira cair durante um desafio da arena, a tentativa atual é reiniciada e o jogador retorna à Clareira.

## Cuca, equipe e progresso

A Cuca fica a sudeste da Clareira, perto da cabana. Aproxime-se e pressione **E** para acessar os serviços. No menu, monte uma equipe de até seis, defina o primeiro combatente, distribua pontos de status, recupere aliados, mude a dificuldade das arenas ou compre poções de cura, ataque, defesa e reanimação. Em **Alterar equipe**, selecione qualquer aliado desbloqueado, inclusive da reserva, e pressione **V** ou clique em **Usar no mapa** para trocar o avatar.

A barra de XP de cada personagem acompanha seu progresso até o nível **15**. Quem dá o golpe final recebe o XP das vitórias que avançam a arena. Subir de nível aumenta os atributos automaticamente. Cada aliado tem um espaço para amuleto, gerenciado em **Alterar equipe**. O Uirapuru dá ao portador na equipe ativa metade do XP obtido por outro aliado. Tatu, Onça, Jurema e Figa dão efeitos de sobrevivência, ataque, cura e saque.

Para gravar manualmente, abra **Alterar equipe** na Cuca e selecione **Salvar jogo**. O jogo também grava marcos de progresso automaticamente. **Continuar** volta à Clareira com a equipe, o inventário e as fases de arena salvas. Saves da versão 1 são compatíveis.

## Testes e pacote

```sh
mvn test
mvn package
java -cp target/rpg-folclore-0.4.1-SNAPSHOT.jar br.folclore.Main
```

`mvn test` roda as verificações de combate e exploração. Para editar mapas, sprites e catálogos, consulte o [guia de manutenção](docs/exploracao.md). As rotas e os resultados dos testes estão no [registro de validação](docs/validacao-exploracao.md).

## Programação orientada a objetos

- **Abstração** representa as operações comuns dos personagens e das habilidades.
- **Encapsulamento** controla alterações de vida, atributos e progressão.
- **Herança** reutiliza o comportamento comum de classes de combate e personagens.
- **Polimorfismo** aplica os comportamentos específicos de cada golpe, item ou tela por meio de interfaces comuns.
