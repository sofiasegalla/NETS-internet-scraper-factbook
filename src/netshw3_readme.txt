
Summary: This homework has three classes, one that contains all web scraping and methods to answer the question,
the other is the Main class - CIA Tester - and it contains most of the writeup and all user interaction, as well as
calling the methods from the CIAParser class. When running CIA Tester, it will start by asking which Question to answer,
you can either respond in the terminal with just the number, or "Question (number)". Then it will ask to fill in the
blanks for whatever modifications you want to make. I didn't know how to italicize or anything so I just do this
step-by-step. Once you enter your modifications, it should print out the answer clearly. Each run of the code will
answer one question. You must rerun the code to answer other questions.

Challenges:
Main challenges I ran into really began in the beginning with understanding where to start. I was completely lost
but after learning about Jsoup and Regex and getting one method done, the rest became easier. The next hardest
part was pattern matching to get specific points. I had to do a lot of reading to teach myself all of this but it
worked out in the end. Understanding edge cases in Regex was very hard and took a lot of trial and error but I think
I was able to take care of a lot of them.
Other than that, the large quantity of code that was written was more than I expected, and i am wondering if I maybe
should have created more classes to make things easier to read. I don't know the ins and outs of IntelliJ or any IDE
for that matter so maybe I am missing shortcuts that would make my code look a little nicer.

Assumption:
- For Question 1, there will be some errors that the code cannot remove for flag colors containing certain colors.
For example, for the colors "red" and "green", the list includes some countries with orange in the flag, mostly
because the flag description contains the word "red" when comparing the flag colors to other countries' flags.

- For questions asking about regions, I made some assumptions as to what those regions are. Here is the CURRENT list of
possible regions:
Central America and the Caribbean
Asia
Middle East
Europe
Africa
Oceania
Europe
Africa
Antarctic Region
Asia
Southeast Asia
North America
South America
Arctic Region

- There are certain outliers to this list that are hard to account for as they would be in their own group. For example,
Iceland is in the Arctic Region, along with only the Arctic Ocean. France may not be sorted into the correct regions
as the CIA world factbook put it into multiple regions.
As for the Caribbean and Central America, if either of these are called, they will be grouped into one region, as
the CIA World Factbook does
- In the Antarctic Region, there is no way land area/coast area ratio, and so it returns Infinity. This is an edge
case I could not solve and it is a less likely question asked
.
- In addition, if the user does not type in exactly the format of these regions, there will be an issue. I am taking
care of that by taking in a set list of all the regions and all the oceans in the world, and if the inputted value
is not one of those regions, I am listing the regions again. I hardcoded it, and I am a little worried that the
hardcoding is not allowed if there is an added/deleted region, but it can be quickly overridden if you just
re-enter the region, so I am hoping that deleting it wasn't the better option...
- I ACTUALLY ended up getting rid of this part. I didn't want to hardcode. Instead, it is worth mentioning that the
interactive part of the code is very janky, if you don't type in the right regions exactly it will give an http
exception, which I know is a bad look.

- Most functions should run fairly quickly (within 20 seconds). Sometimes, when my wifi was even a little bit worse,
it would take up to 2 minutes for some functions to run. In the functions that may take longer, I print out the
answer in increments so you know it is still working. The flag colors probably takes the longest.

