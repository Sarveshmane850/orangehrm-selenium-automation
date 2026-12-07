package com.sarveshmane.orangehrm.dataproviders;

import com.sarveshmane.orangehrm.utils.JsonDataReader;
import org.testng.annotations.DataProvider;

/** All data-driven inputs live in JSON files, so new cases need no code changes. */
public final class TestDataProviders {

    private TestDataProviders() {
    }

    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        return JsonDataReader.asDataProvider("testdata/invalid-logins.json");
    }

    @DataProvider(name = "employees")
    public static Object[][] employees() {
        return JsonDataReader.asDataProvider("testdata/employees.json");
    }
}
