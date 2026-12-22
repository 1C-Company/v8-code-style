# Creating a picture from a file in a form module

When developing forms for standard configurations, only standard images and images contained within the configuration itself are used. Images sourced from external files (or file collections) are not permitted. For actions and objects for which standard images are provided, only those corresponding standard images may be used.

## Noncompliant Code Example

```bsl
Items.Print.Picture = New Picture("C:\Images\Print.png");
```

```bsl
Items.Print.Picture = New Picture(BinaryData, PictureFormat.PNG);
```

```bsl
Commands.Print.Picture = New("Picture", FileName);
```

## Compliant Solution

```bsl
Items.Print.Picture = PictureLib.Print;
```

## See

- [Standard 517: Pictures](https://its.1c.ru/db/v8std#content:517:hdoc)