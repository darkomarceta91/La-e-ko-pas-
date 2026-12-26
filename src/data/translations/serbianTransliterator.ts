export const digraphMap: ReadonlyArray<[string, string]> = [
  ['DŽ', 'Џ'],
  ['Dž', 'Џ'],
  ['dž', 'џ'],
  ['LJ', 'Љ'],
  ['Lj', 'Љ'],
  ['lj', 'љ'],
  ['NJ', 'Њ'],
  ['Nj', 'Њ'],
  ['nj', 'њ'],
];

const charMap: Record<string, string> = {
  A: 'А', a: 'а',
  B: 'Б', b: 'б',
  V: 'В', v: 'в',
  G: 'Г', g: 'г',
  D: 'Д', d: 'д',
  Đ: 'Ђ', đ: 'ђ',
  E: 'Е', e: 'е',
  Ž: 'Ж', ž: 'ж',
  Z: 'З', z: 'з',
  I: 'И', i: 'и',
  J: 'Ј', j: 'ј',
  K: 'К', k: 'к',
  L: 'Л', l: 'л',
  M: 'М', m: 'м',
  N: 'Н', n: 'н',
  O: 'О', o: 'о',
  P: 'П', p: 'п',
  R: 'Р', r: 'р',
  S: 'С', s: 'с',
  T: 'Т', t: 'т',
  Ć: 'Ћ', ć: 'ћ',
  U: 'У', u: 'у',
  F: 'Ф', f: 'ф',
  H: 'Х', h: 'х',
  C: 'Ц', c: 'ц',
  Č: 'Ч', č: 'ч',
  Š: 'Ш', š: 'ш',
};

/**
 * Converts Serbian Latin text (including č, ć, đ, š, ž and digraphs dž, lj, nj)
 * into Serbian Cyrillic while preserving punctuation, numbers, and format specifiers (%d, %s, %f).
 */
export function toCyrillic(input: string): string {
  let out = '';
  let i = 0;
  while (i < input.length) {
    if (input[i] === '%' && i + 1 < input.length) {
      const next = input[i + 1];
      if (next === 'd' || next === 's' || next === 'f') {
        out += input[i] + next;
        i += 2;
        continue;
      }
    }
    let matchedDigraph = false;
    if (i + 1 < input.length) {
      const two = input.slice(i, i + 2);
      for (const [lat, cyr] of digraphMap) {
        if (two === lat) {
          out += cyr;
          i += 2;
          matchedDigraph = true;
          break;
        }
      }
    }
    if (matchedDigraph) continue;

    const ch = input[i];
    out += charMap[ch] ?? ch;
    i += 1;
  }
  return out;
}
