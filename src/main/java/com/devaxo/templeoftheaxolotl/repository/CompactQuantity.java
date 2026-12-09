package com.devaxo.templeoftheaxolotl.repository;
public final class CompactQuantity{private CompactQuantity(){}public static String format(int n){if(n<1000)return Integer.toString(n);double v=n>=1000000?n/1000000.0:n/1000.0;return String.format(java.util.Locale.ROOT,"%.1f",v).replaceAll("\\.0$","")+(n>=1000000?"M":"K");}}
