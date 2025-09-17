package com.khoana.prmslot4.presentation.util;

public class SimpleTextWatcher implements android.text.TextWatcher {
    public interface AfterChanged { void onAfterChanged(String text); }
    private final AfterChanged afterChanged;
    public SimpleTextWatcher(AfterChanged afterChanged) { this.afterChanged = afterChanged; }
    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    @Override public void afterTextChanged(android.text.Editable s) { afterChanged.onAfterChanged(s.toString()); }
}


