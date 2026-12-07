package com.paulincingomba.hardwarehub;
import jakarta.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

public class JakartaRestConfiguration extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new HashSet<>();
        addRestResourceClasses(resources);
        return resources;
    }
 
    private void addRestResourceClasses(Set<Class<?>> resources) {
        // Covers: LoginServlet + RegistrationServlet functionality
        resources.add(com.paulincingomba.hardwarehub.resources.AuthResource.class);
        // Covers: MainServlet functionality
        resources.add(com.paulincingomba.hardwarehub.resources.MainResource.class);
        // Covers: ViewAllServlet functionality
        resources.add(com.paulincingomba.hardwarehub.resources.ItemsResource.class);
        // Covers: BuyItemsServlet + ViewCartItemsServlet functionality
        resources.add(com.paulincingomba.hardwarehub.resources.CartResource.class);
        // Covers: SearchItemsServlet functionality
        resources.add(com.paulincingomba.hardwarehub.resources.SearchResource.class);
        // Admin features: add items, update, delete
        resources.add(com.paulincingomba.hardwarehub.resources.AdminResource.class);
        // Admin reports: inventory, sales, summary
        resources.add(com.paulincingomba.hardwarehub.resources.ReportResource.class);
    }
}
