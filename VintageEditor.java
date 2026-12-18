import pt.iscte.greyditor.Editor;
import pt.iscte.greyditor.Greyditor;
import pt.iscte.greyditor.Selection;

class Node { //Cria objeto Node
    int[][] image; //Cópia completa da imagem
    Node previous; //Ponteiro para o node anterior
}

Node stackTop = null; //Topo do stack

void main(String[] args) {
    Greyditor configuration = new Greyditor("Demo");
    // configure features...
    configuration.addFilter("Lighten", this::lighten, 0, 255);
    configuration.addFilter("Darken", this::darken, 0, 255);
    configuration.addFilter("Contrast", this::contrast, 0, 255);
    configuration.addFilter("Grain", this::grain, 0, 255);
    configuration.addEffect("Mirror Horizontally", this::mirrorH);
    configuration.addEffect("Mirror Vertically", this::mirrorV);
    configuration.addEffect("Margin", this::margin);
    configuration.addEffect("Vignette", this::vignette, -255, 255);
    configuration.addFilter("Invert", this::invert);
    configuration.addOperation("Darken area", this::darkenArea);
    configuration.addEffect("Grid", this::grid);
    configuration.addEffect("Lines", this::lines, 0, 50);
    configuration.addOperation("Square", this::square);
    configuration.addOperation("Expand", this::expand);
    configuration.addOperation("Crop", this::crop);
    configuration.addOperation("Posterize", this::posterize);
    configuration.addOperation("Rotate 90º", this::rotateNinety);
    configuration.addOperation("Blur", this::blur);
    configuration.addOperation("Old", this::antigo);
    configuration.addOperation("Retro", this::retro);
    configuration.addOperation("Copy", this::copy);
    configuration.addOperation("Cut", this::cut);
    configuration.addOperation("Paste", this::paste);
    configuration.addOperation("Undo", this::undo);
    configuration.addLoadOperation("Load");
    configuration.addSaveOperation("Save");
    configuration.open("monalisa.jpg");
    if (args.length == 1)
        configuration.open(args[0]);
    else
        configuration.open();
}

int[][] duplicateImage(int[][] original) { //Cópia da imagem atual
    if (original == null) return null;
    int height = original.length;
    int width = original[0].length;
    int[][] copy = new int[height][width];
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < width; j++) {
            copy[i][j] = original[i][j];
        }
    }
    return copy;
}

void saveState(int[][] image) {
    if (image == null) return;
    Node newNode = new Node(); //Cria novo node para alocar a nova imagem
    newNode.image = duplicateImage(image); //Guarda a imagem antes da operação
    newNode.previous = stackTop; //Referência para o node anterior do stack
    stackTop = newNode; //Novo node vira o topo do stack
}

int[][] clipboard = null; //Clipboard para as funções cut e paste

boolean cutMode = false; //Verificar se é cut ou paste

int invert(int tone) {
    return 255 - tone;
}

int darken(int tone, int intensity) {
    return Math.max(0, tone - intensity);
}

int lighten(int tone, int intensity) {
    return Math.min(255, tone + intensity);
}

int contrast(int tone, int intensity) {
    double perc = 1 + intensity / 100.0;
    int newTone = (int) (128 + (tone - 128) * perc);
    return Math.min(255, Math.max(0, newTone));
}

void mirrorH(int[][] m) {
    for (int i = 0; i < m.length; i++) { //Loop por todas as linhas da imagem
        int left = 0; //Primeiro pixel da linha
        int right = m[i].length - 1; //Último pixel da linha
        while (left < right) { //Enquanto houver pixels para trocar
            int temp = m[i][left]; //Guarda o pixel left em temp
            m[i][left] = m[i][right]; //Pixel left vira pixel right
            m[i][right] = temp; //Pixel right vira pixel left

            left++;
            right--;
        }
    }
}

void mirrorV(int[][] m) {
    int top = 0; //Começa na primeira linha
    int bottom = m.length - 1; //Começa na última linha
    while (top < bottom) { //Enquanto houver linhas por trocar
        int[] temp = m[top]; //Guarda a linha top em temp
        m[top] = m[bottom]; //Linha top vira linha bottom
        m[bottom] = temp; //Linha bottom vira linha top
        top++;
        bottom--;
    }
}

int grain(int tone, int intensity) {
    double random = (Math.random() - 0.5) * (intensity * 2.0 + 1.0); //Math.random() - 0.5: intervalo de -0.5 - 0.5; * 2 para incluir valores negativos e + 1 para evitar o 0
    int newTone = (int) (tone + random);
    newTone = Math.max(0, Math.min(255, newTone));
    return newTone;
}

void margin(int[][] image) {
    saveState(image);

    int height = image.length;
    int width = image[0].length;
    int margin = 20;
    if (height < margin * 2 || width < margin * 2) { //Ajusta a margem se a imagem for pequena
        margin = Math.min(height, width) / 10;
    }
    for (int i = 0; i < margin; i++) {
        for (int j = 0; j < width; j++) {
            image[i][j] = 255;
        }
    }
    for (int i = height - margin; i < height; i++) {
        for (int j = 0; j < width; j++) {
            image[i][j] = 255;
        }
    }
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < margin; j++) {
            image[i][j] = 255;
        }
    }
    for (int i = 0; i < height; i++) {
        for (int j = width - margin; j < width; j++) {
            image[i][j] = 255;
        }
    }
}

int[][] square(int[][] image) {
    int side = Math.min(image.length, image[0].length);

    saveState(image);

    int[][] square = new int[side][side];
    for (int y = 0; y < side; y++)
        for (int x = 0; x < side; x++)
            square[y][x] = image[y][x];
    return square;
}

void vignette(int[][] m, int intensity) {
    int height = m.length;
    int width = m[0].length;
    double mX = width / 2.0; //Encontrar centro da imagem
    double mY = height / 2.0;
    double dMax = Math.sqrt((mX * mX + mY * mY)); //Maior distância possível (centro ao canto)
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < width; j++) {
            double a = j - mX; //Distância horizontal ao centro
            double b = i - mY; //Distância vertical ao centro
            double dC = Math.sqrt((a * a) + (b * b)); //Distância do pixel ao centro
            double factor = dC / dMax; //Diz o quão longe o pixel está do centro
            double adjust = factor * Math.abs(intensity);
            int tone = m[i][j];
            int newTone;
            if (intensity > 0) {
                newTone = darken(tone, (int) adjust);
            } else if (intensity < 0) {
                newTone = lighten(tone, (int) adjust);
            } else {
                newTone = tone;
            }
            if (newTone > 255) newTone = 255;
            if (newTone < 0) newTone = 0;
            m[i][j] = newTone;
        }
    }
}

void grid(int[][] image) {
    int hspace = (image[0].length + 2) / 3;
    int vspace = (image.length + 2) / 3;
    // horizontal lines
    for (int y = vspace; y < image.length; y += vspace)
        for (int x = 0; x < image[y].length; x++)
            image[y][x] = 200;
    // vertical lines
    for (int x = hspace; x < image[0].length; x += hspace)
        for (int y = 0; y < image.length; y++)
            image[y][x] = 200;
}

void lines(int[][] image, int spacing) {
    if (spacing == 0)
        return;
    for (int y = 0; y < image.length; y += spacing)
        for (int x = 0; x < image[y].length; x++)
            image[y][x] = 0;
}

int[][] darkenArea(int[][] image, Editor editor) {
    Selection selection = editor.getSelection();
    if (selection == null) {
        editor.message("Please select an area of the image.");
    } else {
        saveState(image);
        int factor = editor.getInteger("Intensity?");
        for (int y = selection.y(); y < selection.y() + selection.height(); y++)
            for (int x = selection.x(); x < selection.x() + selection.width(); x++)
                image[y][x] = Math.max(0, image[y][x] - factor);
    }
    return null;
}

int[][] expand(int[][] image, Editor editor) {
    int height = editor.getInteger("Height?");
    int width = editor.getInteger("Width?");
    int imageHeight = image.length;
    int imageWidth = image[0].length;

    saveState(image);

    if (height < imageHeight || width < imageWidth) {
        editor.message("New size must be larger than current image.");
        return null;
    }
    int[][] result = new int[height][width]; //Cria uma nova matriz preenchida com preto
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < width; j++) {
            result[i][j] = 0;
        }
    }
    for (int i = 0; i < imageHeight; i++) { //Copia a imagem original para dentro da nova
        for (int j = 0; j < imageWidth; j++) {
            result[i][j] = image[i][j];
        }
    }
    return result;
}

int[][] crop(int[][] image, Editor editor) {
    Selection sel = editor.getSelection();
    if (sel == null) {
        editor.message("Select a location to paste.");
        return null;
    }
    if (sel == null) {
        editor.message("Please select an area to crop.");
        return null; // não faz nada
    }

    saveState(image);

    int x = sel.x(); //(x, y) Canto superior esquerdo da área selecionada
    int y = sel.y();
    int width = sel.width();
    int height = sel.height();
    int[][] result = new int[height][width]; //Cria uma nova matriz do tamanho da área selecionada
    for (int i = 0; i < height; i++) { //Copiar os pixels da imagem original para a nova matriz
        for (int j = 0; j < width; j++) {
            result[i][j] = image[i + y][j + x];
        }
    }
    return result;
}

int[][] posterize(int[][] image, Editor editor) {
    int levels = editor.getInteger("Number of tones?");
    if (levels < 2) {
        editor.message("Must be at least 2 levels.");
        return null;
    }
    int height = image.length;
    int width = image[0].length;

    saveState(image);

    int[][] result = new int[height][width];
    double interval = 256.0 / levels; //Calcula o intervalo entre tons
    for (int i = 0; i < height; i++) { //Transformar cada pixel
        for (int j = 0; j < width; j++) {
            int tone = image[i][j]; //Lê o valor original do pixel
            int newTone = (int) ((tone / interval)) * (int) interval; //Divide o tone pelo interval e multiplica novamente por interval para dar o valor representativo dos pixels daquele grupo
            if (newTone > 255) newTone = 255; //Evita erros de arredondamento
            if (newTone < 0) newTone = 0;
            result[i][j] = newTone;
        }
    }
    return result;
}

int[][] rotateNinety(int[][] image, Editor editor) {
    int[][] result = new int[image[0].length][image.length]; //Cria uma nova matriz com dimensões invertidas

    saveState(image);

    for (int i = 0; i < image.length; i++) {
        for (int j = 0; j < image[0].length; j++) {
            result[j][image.length - i - 1] = image[i][j]; //Fórmula da rotação: o número da coluna torna-se o número da linha e as linhas são invertidas (espelhamento vertical)
        }
    }
    return result;
}

int[][] blur(int[][] image, Editor editor) {
    int r = editor.getInteger("Radius?");
    int height = image.length;
    int width = image[0].length;

    saveState(image);

    int[][] result = new int[height][width];
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < width; j++) {
            int s = 0; //Soma dos valores de cada pixel
            int c = 0; //Conta quantos pixels foram somados
            for (int dI = -r; dI <= r; dI++) { //Deslocamentos para percorrer os pixels vizinhos de cada pixel
                for (int dJ = -r; dJ <= r; dJ++) {
                    int nI = i + dI; //Calcula os índices dos pixels vizinhos
                    int nJ = j + dJ;
                    if (nI >= 0 && nI < height && nJ >= 0 && nJ < width) { //Verifica se está dentro da iamgem
                        s += image[nI][nJ]; //Soma o tom do vizinho
                        c++;
                    }
                }
            }
            result[i][j] = s / c; //Calcula a média dos tons
        }
    }
    return result;
}

int[][] antigo(int[][] image, Editor editor) {
    int intensity = editor.getInteger("Intensity");

    saveState(image);

    int[][] result = new int[image.length][image[0].length]; //Cria uma matriz nova para guardar o resultado
    for (int i = 0; i < image.length; i++) {
        for (int j = 0; j < image[1].length; j++) {
            result[i][j] = grain(image[i][j], intensity); //Aplica grain pixel por pixel
        }
    }
    vignette(result, intensity); //Aplica a vinheta
    margin(result); //Aplica a margem
    return result;
}

int[][] retro(int[][] image, Editor editor) {
    saveState(image);

    image = blur(image, editor); //Aplica o efeito blur
    int intensity = editor.getInteger("Intensity");
    vignette(image, intensity);
    for (int i = 0; i < image.length; i++) {
        for (int j = 0; j < image[1].length; j++) {
            image[i][j] = contrast(image[i][j], intensity); //Aplica o contraste em cada pixel
        }
    }
    vignette(image, intensity); //Aplica a vinheta
    return image;
}

int[][] copy(int[][] image, Editor editor) {
    Selection sel = editor.getSelection();
    if (sel == null) {
        editor.message("Select a location to paste.");
        return null;
    }
    //Coordenadas da seleção
    int x = sel.x();
    int y = sel.y();
    int height = sel.height();
    int width = sel.width();
    int[][] selection = new int[height][width]; //Matriz onde a cópia será armazenada
    for (int i = 0; i < height; i++) { //Copia pixel por pixel a imagem original
        for (int j = 0; j < width; j++) {
            selection[i][j] = image[y + i][x + j];
        }
    }
    clipboard = selection; //Guarda a seleção no clipboard
    cutMode = false; //Garante que não é corte e sim cópia
    editor.message("Selection copied!");
    return null;

}

int[][] cut(int[][] image, Editor editor) {
    Selection sel = editor.getSelection();
    if (sel == null) {
        editor.message("Select a location to paste.");
        return null;
    }

    saveState(image);

    //Coordenadas da seleção
    int x = sel.x();
    int y = sel.y();
    int height = sel.height();
    int width = sel.width();
    int[][] selection = new int[height][width]; //Matrix onde a parte cortada é guardada
    for (int i = 0; i < height; i++) {
        for (int j = 0; j < width; j++) {
            selection[i][j] = image[y + i][x + j]; //Copia os pixels da seleção
            image[y + i][x + j] = 255; //Apaga os pixels da imagem original
        }
    }


    clipboard = selection; //Guarda a seleção no clipboard
    cutMode = true; //Indica que a operação foi um cut
    return image;
}

int[][] paste(int[][] image, Editor editor) {
    if (clipboard == null) {
        editor.message("Clipboard is empty!"); //Verifica se o clipboard está vazio ou não
        return null;
    }
    Selection sel = editor.getSelection();
    if (sel == null) {
        editor.message("Select a location to paste."); //Verifica se o utilizador escolheu o local para colar
        return null;
    }
    //Coordenadas da seleção
    int y = sel.y();
    int x = sel.x();
    int[][] result = image; //Tudo que for modificado em result -> é modificado em image
    for (int i = 0; i < clipboard.length; i++) { //Cola pixel por pixel
        for (int j = 0; j < clipboard[0].length; j++) {
            //Deslocamentos na imagem para colar a seleção completa na imagem
            int dY = y + i;
            int dX = x + j;
            if (dY >= 0 && dY < image.length && dX >= 0 && dX < image[0].length) { //Verifica se a colagem não ultrapassa os limites da imagem
                result[dY][dX] = clipboard[i][j];
            }
        }
    }
    if (cutMode) { //Se o paste veio de um cut -> limpa o clipboard
        clipboard = null;
        cutMode = false;
        editor.message("Clipboard cleared");
    }
    return result;
}

int[][] undo(int[][] image, Editor editor) {
    if (stackTop == null) {
        editor.message("Nothing left to undo."); //Verifica se existe algo para desfazer
        return null;
    }
    int[][] previousImage = stackTop.image; //Obtêm a imagem guardada no topo do stack
    stackTop = stackTop.previous; //Retira o topo do stack e substitui por outro node
    return previousImage;
}