/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import android.content.res.ColorStateList;
import android.widget.EditText;
import android.widget.CompoundButton;
/** Apply semantic Form colors without replacing native input, IME or accessibility behavior. */
public final class FormFields {
 private FormFields(){}
 public static EditText input(EditText field,FormColors form){
  field.setTextColor(form.text);
  field.setHintTextColor(form.secondaryText);
  field.setBackgroundTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_focused},new int[]{}},new int[]{form.focus,form.controlBorder}));
  field.setHighlightColor(form.hover);
  return field;
 }
 public static void check(CompoundButton button,FormColors form){
  button.setTextColor(form.text);
  button.setButtonTintList(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{android.R.attr.state_checked},new int[]{}},new int[]{form.secondaryText,form.accentText,form.controlBorder}));
 }
}
