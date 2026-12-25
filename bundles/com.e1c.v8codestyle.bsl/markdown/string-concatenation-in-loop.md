# Bulk string concatenation

Accumulating a string by concatenation in a loop is not recommended

## Incorrect

```bsl
For ColumnNumber = 1 To Template.TableWidth Do
 	ExtractedText = ExtractedText + Chars.LF + AreaText;
	// ...
EndFor
```

## Correct

```bsl
ExtractedTexts = New Array;
 	For ColumnNumber = 1 To Template.TableWidth Do
 	ExtractedTexts.Add(AreaText);
	// ...
EndFor

ExtractedText = StrConcat(ExtractedTexts, Chars.LF);
```

## See

[Standart](https://kb.1ci.com/1C_Enterprise_Platform/Guides/Developer_Guides/1C_Enterprise_Development_Standards/Code_conventions/Using_applied_objects_and_universal_value_collections/Bulk_string_concatenation/?language=en)