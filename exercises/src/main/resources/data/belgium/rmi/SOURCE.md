# The rain of July 2021 in Belgium

- **What:** the rain around six rivers, for every hour from 13 July at 2:00 to 17 July at 2:00 in 2021: `meuse_rain_july_2021.csv`
- **Made by:** Michel Journée, Edouard Goudenhoofdt and Laurent Delobbe, with the measurements of the Royal Meteorological Institute of Belgium (RMI), the Service public de Wallonie (SPW), the Hydrological Information Center (HIC) and the Flanders Environment Agency (VMM)
- **License:** CC BY 4.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Journée, M., Goudenhoofdt, E. and Delobbe, L.: Observational rainfall data of the 2021 mid-July flood event in Belgium, RMI, SPW, HIC, VMM, https://zenodo.org/records/7739983"
- **From:** [Zenodo](https://zenodo.org/records/7739983), the file `RainGaugesData_FLOOD21_5min.csv`, downloaded on 26 December 2026
- **What we changed:** the file has the rain of every 5 minutes in 168 rain gauges. The program [meuse.py](../../../../../../../tools/meuse.py) makes hours of it. For the rain between the gauges, it takes the 12 closest ones, and the closer a gauge is, the heavier it counts. After that, it takes the average for the land around each river, on points 2.5 kilometers apart.
- **Good to know:** the makers of the data calculated the rain around the Vesdre, the Amblève and the Ourthe as well, with a better method, in [their article](https://hess.copernicus.org/articles/27/3169/2023/hess-27-3169-2023.pdf). In 72 hours, they found 189, 139 and 132 millimeters. We find 192, 138 and 132. For the Sambre, we only have the rain in Belgium.
