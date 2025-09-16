# NETS 150 Homework 3

---

### 1. Does Java have a URI class? If yes, list two differences between the URI class and the URL class in Java? (5 points)

Java does have a URI class, the URL class being a part of the URI class. The URI class does not contain protocol specification, while the URL class does, and also details what type of protocol is used. In addition, since a URL is part of a URI a URI may not be a URL. A URL is usually specified with a scheme that is used to identify the protocol used to access the URL, which has to start with a scheme such as `http`, `https`, `news`, `file`, etc. A URI will not necessarily start with these schemes.

---

### 2. What happens if the URL constructor’s parameter is given an invalid URL (such as “www.cis.upenn.edu”)? (5 points)

If the URL constructor is given an invalid URL, it will return a `MalformedURLException`, as the URL does not have the necessary protocol at the front. For example, if we add `https://` to the front of `www.cis.upenn.edu`, it will return a valid code. Without the proper scheme, the URL class will tell you “no protocol”.

---

### 3. Paper Program – modify the URLGetter code from class (posted in Canvas) so that it now has an additional method `getRedirectURL()` that returns the redirected URL if the server returns a 3xx response code. (10 points)

```java
public String getRedirectURL() {
    String newURL = "";
    try {
        int code = httpConnection.getResponseCode();
        if ((code / 100) == 3) {
            newURL = connection.getHeaderField("Location");
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
    return newURL;
}
