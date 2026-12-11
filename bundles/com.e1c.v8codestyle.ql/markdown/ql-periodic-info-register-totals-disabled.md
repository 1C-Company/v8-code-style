# Enabling Totals for Periodic Information Registers

In a query using SliceLast/SliceFirst on periodic registers, it is recommended to enable SliceLast/SliceFirst totals when all of the following conditions are met:
1. 1st argument - the parameter is not specified
2. 2nd argument - the filter uses only dimensions or only common attributes set to the "Independent and compatible" mode
3. 2nd argument — the filter does not contain a subquery

## Incorrect

In ItemPrices, "Enable totals: slice last" is disabled

```bsl
SELECT * FROM InformationRegister.ItemPrices.SliceLast(, Dimension = &Dimension)

SELECT 
	* 
FROM 
InformationRegister.ItemPrices.SliceLast(, CommonAttributeIndependentAndCompatible = &Parameter)
```

## Correct

In ItemPrices, "Enable totals: slice last" is enabled

## See

[Standard](https://kb.1ci.com/1C_Enterprise_Platform/Guides/Developer_Guides/1C_Enterprise_Development_Standards/Data_processing/Query_optimization/Enabling_totals_for_periodic_information_registers/?language=en)