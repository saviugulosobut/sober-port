# Etapa 2: troca as classes de entrada da 1.21.11 e cria as pontes dos metodos de Screen
import pathlib
import re

P = 'dev.sober.compat.'
CLASSES = {'class_11908': 'TeclaInput', 'class_11905': 'CaractereInput', 'class_11909': 'CliqueInput', 'class_11910': 'BotaoInput'}
K, C, M = P + 'TeclaInput', P + 'CaractereInput', P + 'CliqueInput'


def ponte(metodo, nome, var, resto):
    if metodo == '25404':
        return f'@Override\n   public boolean keyPressed(int k, int s, int m) {{\n      return {nome}(new {K}(k, s, m));\n   }}'
    if metodo == '25400':
        return f'@Override\n   public boolean charTyped(char c, int m) {{\n      return {nome}(new {C}(c, m));\n   }}'
    if metodo == '25402':
        return (f'@Override\n   public boolean mouseClicked(double x, double y, int b) {{\n'
                f'      return {nome}({M}.de(x, y, b), {P}CliqueDuplo.checar(this, b));\n   }}')
    if metodo == '25403':
        return (f'@Override\n   public boolean mouseDragged(double x, double y, int b, double dx, double dy) {{\n'
                f'      return {nome}({M}.de(x, y, b), dx, dy);\n   }}')
    return f'@Override\n   public boolean mouseReleased(double x, double y, int b) {{\n      return {nome}({M}.de(x, y, b));\n   }}'


SUPER = {
    '25404': lambda a: f'super.keyPressed({a[0]}.comp_4795(), {a[0]}.comp_4796(), {a[0]}.comp_4797())',
    '25400': lambda a: f'super.charTyped((char){a[0]}.comp_4793(), {a[0]}.comp_4794())',
    '25402': lambda a: f'super.mouseClicked({a[0]}.comp_4798(), {a[0]}.comp_4799(), {a[0]}.method_74245())',
    '25403': lambda a: f'super.mouseDragged({a[0]}.comp_4798(), {a[0]}.comp_4799(), {a[0]}.method_74245(), {a[1]}, {a[2]})',
    '25406': lambda a: f'super.mouseReleased({a[0]}.comp_4798(), {a[0]}.comp_4799(), {a[0]}.method_74245())',
}
NOMES = {'25404': 'tecla', '25400': 'caractere', '25402': 'clique', '25403': 'arrasto', '25406': 'soltar'}

for arq in pathlib.Path('src/main/java').rglob('*.java'):
    if arq.parent.name == 'compat':
        continue
    antes = arq.read_text(encoding='utf-8')
    novo = antes
    for velho, atual in CLASSES.items():
        novo = re.sub(r'^import net\.minecraft\.%s;\n' % velho, '', novo, flags=re.M)
        novo = re.sub(r'\b(?:net\.minecraft\.)?%s\b' % velho, P + atual, novo)
    if novo == antes:
        continue

    def declaracao(m):
        metodo, args = m.group(1), m.group(2)
        if P not in args:
            return m.group(0)
        nome = f'{NOMES[metodo]}_{arq.stem}'
        return ponte(metodo, nome, None, None) + f'\n\n   public boolean {nome}({args}) {{'

    novo = re.sub(r'(?:@Override\s+)?public boolean method_(25400|25402|25403|25404|25406)\(([^)]*)\) \{', declaracao, novo)

    def chamada(m):
        args = [a.strip() for a in m.group(2).split(',')]
        return SUPER[m.group(1)](args)

    novo = re.sub(r'super\.method_(25400|25402|25403|25404|25406)\(([^()]*)\)', chamada, novo)
    arq.write_text(novo, encoding='utf-8')
