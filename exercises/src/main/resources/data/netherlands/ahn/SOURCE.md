# The heights of the Netherlands (AHN)

- **What:** the average height of the ground in squares of 500 by 500 meters, for the whole country: `heights.txt`
- **Made by:** [Actueel Hoogtebestand Nederland](https://www.ahn.nl) (AHN), of Rijkswaterstaat, the water authorities and the provinces. Airplanes measured the height with a laser
- **License:** CC0 1.0, so free for everybody: see [the page of the data](https://data.overheid.nl/dataset/47567-actueel-hoogtebestand-nederland--ahn--dtm). The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: AHN."
- **From:** the [web service of PDOK](https://service.pdok.nl/rws/ahn/wcs/v1_0?request=GetCapabilities&service=WCS), the layer `dtm_05m`, downloaded on 26 December 2026
- **What we changed:** the program [netherlands_heights.py](../../../../../../../tools/netherlands_heights.py) asks for the height at places 100 meters apart, and takes the average of the 25 places in every square. A square is land if at least 13 of them have a height, and if at least half of the square is in a Dutch province. All other squares are water or another country. For the provinces, we used the [outlines of CBS and Kadaster](../cbs/SOURCE.md).
- **Good to know:** the heights are above NAP, the Dutch zero for heights, which is about the height of the sea. In `dtm`, houses and trees are taken away. Water has no height. A dike is much narrower than a square, so you can't see it in these numbers. The land in this file is 34,750 square kilometers. That is a bit too much, because small lakes and canals are in squares of land.
