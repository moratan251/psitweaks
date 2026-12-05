package com.moratan251.psitweaks.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * イデアストレージの画面に並べるエントリ（検索で絞り込み、並べ替えたもの）。画面は 1 フレームに何度も（グリッド・スクロール
 * バー・マウスの下のエントリ・JEI/EMI）これを求めるので、エントリ・検索の文字・並べ順のどれかが変わったときだけ作り直す。
 * 返すリストは書き換えないこと。
 */
public final class IdeaStorageFilteredEntries {
    private List<IdeaStorageDisplayEntry> source;
    private int sourceRevision;
    private String filter;
    private IdeaStorageSortMode mode;
    private List<IdeaStorageDisplayEntry> result = List.of();

    /** {@code revision} は {@code entries} の中身を書き換えるたびに変えること。 */
    public List<IdeaStorageDisplayEntry> get(List<IdeaStorageDisplayEntry> entries, int revision, String filter,
                                             IdeaStorageSortMode mode) {
        if (entries != source || revision != sourceRevision || !filter.equals(this.filter) || mode != this.mode) {
            result = compute(entries, filter, mode);
            source = entries;
            sourceRevision = revision;
            this.filter = filter;
            this.mode = mode;
        }
        return result;
    }

    /** フィルタ適用後、{@code mode} で並べ替えた表示リスト（PORT は元順のまま）。 */
    public static List<IdeaStorageDisplayEntry> compute(List<IdeaStorageDisplayEntry> entries, String filter,
                                                        IdeaStorageSortMode mode) {
        List<IdeaStorageDisplayEntry> filtered;
        if (filter.isEmpty()) {
            filtered = entries;
        } else {
            String needle = filter.toLowerCase(Locale.ROOT);
            filtered = new ArrayList<>();
            for (IdeaStorageDisplayEntry entry : entries) {
                String name = entry.displayName().getString().toLowerCase(Locale.ROOT);
                String id = entry.resourceId().toString();
                if (name.contains(needle) || id.contains(needle)) {
                    filtered.add(entry);
                }
            }
        }
        if (mode == IdeaStorageSortMode.PORT) {
            return filtered;
        }
        // entries は不変リストの場合があるため、ソートはコピーに対して行う
        List<IdeaStorageDisplayEntry> sorted = new ArrayList<>(filtered);
        sorted.sort(mode.comparator());
        return sorted;
    }
}
