import React, { useState } from 'react';
import { FolderPlus, Pencil, Plus, Trash2 } from 'lucide-react';
import { CustomWordCategory, CustomWordPairItem, Difficulty } from '../data/models';
import { AppStrings, difficultyTitle, fmt } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  LuxurySecondaryButton,
  ScreenTopBar,
  SelectPill,
  SettingSwitchRow,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface CustomWordsScreenProps {
  strings: AppStrings;
  categories: CustomWordCategory[];
  pairs: CustomWordPairItem[];
  onBack: () => void;
  onAddCategory: (name: string) => void;
  onToggleCategory: (categoryId: string, enabled: boolean) => void;
  onDeleteCategory: (categoryId: string) => void;
  onSavePair: (pair: Omit<CustomWordPairItem, 'id'>, editId?: string) => void;
  onDeletePair: (pairId: string) => void;
}

const PAIR_DIFFICULTIES: Difficulty[] = [Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD];

export const CustomWordsScreen: React.FC<CustomWordsScreenProps> = ({
  strings,
  categories,
  pairs,
  onBack,
  onAddCategory,
  onToggleCategory,
  onDeleteCategory,
  onSavePair,
  onDeletePair,
}) => {
  const [catModalOpen, setCatModalOpen] = useState(false);
  const [catName, setCatName] = useState('');
  const [catError, setCatError] = useState<string | null>(null);

  const [pairModalState, setPairModalState] = useState<{
    categoryId: string;
    editId?: string;
    wordA: string;
    wordB: string;
    difficulty: Difficulty;
  } | null>(null);
  const [pairError, setPairError] = useState<string | null>(null);

  const handleSaveCategory = () => {
    const trimmed = catName.trim();
    if (!trimmed) {
      setCatError(strings.validationEmptyCategory);
      return;
    }
    onAddCategory(trimmed);
    setCatName('');
    setCatError(null);
    setCatModalOpen(false);
  };

  const handleSavePair = () => {
    if (!pairModalState) return;
    const a = pairModalState.wordA.trim();
    const b = pairModalState.wordB.trim();
    if (!a || !b) {
      setPairError(strings.validationEmptyWords);
      return;
    }
    if (a.toLowerCase() === b.toLowerCase()) {
      setPairError(strings.validationSameWords);
      return;
    }
    onSavePair(
      {
        categoryId: pairModalState.categoryId,
        wordA: a,
        wordB: b,
        difficulty: pairModalState.difficulty,
      },
      pairModalState.editId,
    );
    setPairError(null);
    setPairModalState(null);
  };

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.customWords}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-10 pt-2">
        <p className="px-1 text-[13.5px] font-medium text-muted-grey">
          {strings.customWordsSubtitle}
        </p>

        <GoldPrimaryButton
          text={strings.addCategory}
          icon={FolderPlus}
          color="#5B8DEF"
          onClick={() => {
            setCatName('');
            setCatError(null);
            setCatModalOpen(true);
          }}
          height={52}
        />

        {categories.length === 0 ? (
          <LuxuryCard className="p-8 text-center">
            <p className="text-[14px] font-semibold text-muted-grey">
              {strings.noCustomCategories}
            </p>
          </LuxuryCard>
        ) : (
          categories.map((cat) => {
            const catPairs = pairs.filter((p) => p.categoryId === cat.id);
            return (
              <LuxuryCard key={cat.id} className="p-4">
                <div className="flex items-start justify-between gap-3">
                  <div className="min-w-0 flex-1">
                    <div className="truncate text-[17px] font-black text-charcoal">{cat.name}</div>
                    <div className="mt-1">
                      <SoftPillBadge
                        text={fmt(strings.pairCountFormat, catPairs.length)}
                        backgroundColor="#EDF3FE"
                        textColor="#3A6FD4"
                      />
                    </div>
                  </div>
                  <button
                    type="button"
                    aria-label={strings.delete}
                    onClick={() => onDeleteCategory(cat.id)}
                    className="flex h-9 w-9 shrink-0 cursor-pointer items-center justify-center rounded-[12px] bg-coral-surface text-coral-dark"
                  >
                    <Trash2 size={16} />
                  </button>
                </div>

                <div className="mt-3 border-t border-soft-border pt-3">
                  <SettingSwitchRow
                    title={cat.name}
                    checked={cat.enabled}
                    onChange={(enabled) => onToggleCategory(cat.id, enabled)}
                  />
                </div>

                <div className="mt-3 flex flex-col gap-2">
                  {catPairs.length === 0 ? (
                    <div className="rounded-[12px] bg-warm-bg px-3 py-2.5 text-[12.5px] font-medium text-muted-grey">
                      {strings.noPairsInCategory}
                    </div>
                  ) : (
                    catPairs.map((pair) => (
                      <div
                        key={pair.id}
                        className="flex items-center justify-between gap-2 rounded-[14px] bg-warm-bg px-3 py-2.5"
                      >
                        <div className="min-w-0 flex-1">
                          <div className="truncate text-[14px] font-extrabold text-charcoal">
                            {pair.wordA} / {pair.wordB}
                          </div>
                          <div className="text-[11px] font-bold text-muted-grey">
                            {difficultyTitle(strings, pair.difficulty)}
                          </div>
                        </div>
                        <div className="flex shrink-0 items-center gap-1.5">
                          <button
                            type="button"
                            aria-label={strings.edit}
                            onClick={() => {
                              setPairError(null);
                              setPairModalState({
                                categoryId: cat.id,
                                editId: pair.id,
                                wordA: pair.wordA,
                                wordB: pair.wordB,
                                difficulty: pair.difficulty,
                              });
                            }}
                            className="flex h-8 w-8 cursor-pointer items-center justify-center rounded-[10px] bg-white text-charcoal shadow-sm"
                          >
                            <Pencil size={14} />
                          </button>
                          <button
                            type="button"
                            aria-label={strings.delete}
                            onClick={() => onDeletePair(pair.id)}
                            className="flex h-8 w-8 cursor-pointer items-center justify-center rounded-[10px] bg-coral-surface text-coral-dark"
                          >
                            <Trash2 size={14} />
                          </button>
                        </div>
                      </div>
                    ))
                  )}
                </div>

                <div className="mt-3">
                  <LuxurySecondaryButton
                    text={strings.addWordPair}
                    icon={Plus}
                    accentColor="#3A6FD4"
                    height={46}
                    onClick={() => {
                      setPairError(null);
                      setPairModalState({
                        categoryId: cat.id,
                        wordA: '',
                        wordB: '',
                        difficulty: Difficulty.NORMAL,
                      });
                    }}
                  />
                </div>
              </LuxuryCard>
            );
          })
        )}
      </div>

      {/* Add Category Modal */}
      {catModalOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-charcoal/45 p-5 backdrop-blur-[2px]"
          onClick={() => setCatModalOpen(false)}
          role="dialog"
          aria-modal="true"
        >
          <div
            className="w-full max-w-[380px] rounded-[26px] border-[1.5px] border-soft-border bg-card-white p-6 shadow-xl animate-scale-pop-in"
            onClick={(e) => e.stopPropagation()}
          >
            <h2 className="text-[20px] font-extrabold text-charcoal">{strings.addCategory}</h2>
            <input
              type="text"
              maxLength={28}
              value={catName}
              onChange={(e) => {
                setCatName(e.target.value);
                setCatError(null);
              }}
              onKeyDown={(e) => e.key === 'Enter' && handleSaveCategory()}
              placeholder={strings.categoryNameHint}
              autoFocus
              className="mt-4 w-full rounded-[14px] border border-soft-border bg-warm-bg px-3.5 py-3 text-[15px] font-bold text-charcoal outline-none focus:border-blue-accent"
            />
            {catError && (
              <p className="mt-2 text-[12.5px] font-bold text-coral-dark">{catError}</p>
            )}
            <div className="mt-5 flex flex-col gap-2">
              <GoldPrimaryButton text={strings.save} color="#5B8DEF" onClick={handleSaveCategory} height={48} />
              <LuxurySecondaryButton text={strings.cancel} onClick={() => setCatModalOpen(false)} height={46} />
            </div>
          </div>
        </div>
      )}

      {/* Add / Edit Word Pair Modal */}
      {pairModalState && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-charcoal/45 p-5 backdrop-blur-[2px]"
          onClick={() => setPairModalState(null)}
          role="dialog"
          aria-modal="true"
        >
          <div
            className="w-full max-w-[400px] rounded-[26px] border-[1.5px] border-soft-border bg-card-white p-6 shadow-xl animate-scale-pop-in"
            onClick={(e) => e.stopPropagation()}
          >
            <h2 className="text-[20px] font-extrabold text-charcoal">
              {pairModalState.editId ? strings.edit : strings.addWordPair}
            </h2>

            <div className="mt-4 flex flex-col gap-3">
              <input
                type="text"
                maxLength={32}
                value={pairModalState.wordA}
                onChange={(e) => {
                  setPairModalState({ ...pairModalState, wordA: e.target.value });
                  setPairError(null);
                }}
                placeholder={strings.wordAHint}
                autoFocus
                className="w-full rounded-[14px] border border-soft-border bg-warm-bg px-3.5 py-3 text-[15px] font-bold text-charcoal outline-none focus:border-blue-accent"
              />
              <input
                type="text"
                maxLength={32}
                value={pairModalState.wordB}
                onChange={(e) => {
                  setPairModalState({ ...pairModalState, wordB: e.target.value });
                  setPairError(null);
                }}
                placeholder={strings.wordBHint}
                className="w-full rounded-[14px] border border-soft-border bg-warm-bg px-3.5 py-3 text-[15px] font-bold text-charcoal outline-none focus:border-blue-accent"
              />

              <div className="flex flex-wrap gap-2 pt-1">
                {PAIR_DIFFICULTIES.map((diff) => (
                  <SelectPill
                    key={diff}
                    text={difficultyTitle(strings, diff)}
                    selected={pairModalState.difficulty === diff}
                    accentColor="#5B8DEF"
                    onClick={() => setPairModalState({ ...pairModalState, difficulty: diff })}
                  />
                ))}
              </div>

              {(pairModalState.wordA.trim() || pairModalState.wordB.trim()) && (
                <div className="rounded-[12px] bg-blue-surface px-3.5 py-2.5 text-[12.5px] font-bold text-blue-dark">
                  {strings.previewPair}: {pairModalState.wordA.trim() || '—'} /{' '}
                  {pairModalState.wordB.trim() || '—'}
                </div>
              )}

              {pairError && (
                <p className="text-[12.5px] font-bold text-coral-dark">{pairError}</p>
              )}
            </div>

            <div className="mt-5 flex flex-col gap-2">
              <GoldPrimaryButton text={strings.save} color="#2DA87C" onClick={handleSavePair} height={48} />
              <LuxurySecondaryButton text={strings.cancel} onClick={() => setPairModalState(null)} height={46} />
            </div>
          </div>
        </div>
      )}
    </TableBackdropBox>
  );
};
