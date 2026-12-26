# MIT Election Data and Science Lab

- **What:** the votes for president of the United States on 5 November 2024, for every county: `votes_2024.csv`
- **Made by:** the [MIT Election Data and Science Lab](https://electionlab.mit.edu)
- **License:** CC0 1.0, so free for everybody. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "MIT Election Data and Science Lab, 2018, County Presidential Election Returns 2000-2024, https://doi.org/10.7910/DVN/VOQCHQ, Harvard Dataverse."
- **From:** a [copy of countypres_2000-2024.csv](https://minio.lab.sspcloud.fr/lgaliana/data/python-ENSAE/countypres_2000-2024.csv) for a course of the school ENSAE Paris, downloaded on 26 December 2026. That day, the [Harvard Dataverse](https://doi.org/10.7910/DVN/VOQCHQ), where the file comes from, was closed for maintenance.
- **What we changed:** the program [us_election.py](../../../../../../../tools/us_election.py) keeps only 2024, and adds up all other candidates as "Others". Alaska doesn't count its votes in the way of the counties, so here it is one area. We added Kansas City to Jackson County, in Missouri, because most of the city is there.
- **Good to know:** we compared the totals with the [official results](https://www.fec.gov/resources/cms-content/documents/2024presgeresults.pdf) of the Federal Election Commission. For Donald Trump, 113 votes are missing here, and for Kamala Harris 5,099, of more than 155 million votes.
