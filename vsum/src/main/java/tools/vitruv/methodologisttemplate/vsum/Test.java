package tools.vitruv.methodologisttemplate.vsum;

import tools.vitruv.framework.vsum.VirtualModelBuilder;
import tools.vitruv.framework.vsum.VirtualModel;
import tools.vitruv.framework.vsum.internal.InternalVirtualModel;
import tools.vitruv.change.testutils.TestUserInteraction;
import tools.vitruv.change.propagation.ChangePropagationMode;
import tools.vitruv.framework.views.CommittableView;
import tools.vitruv.framework.views.View;
import tools.vitruv.framework.views.ViewTypeFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;


import tools.vitruv.methodologisttemplate.model.io.ModelFactory;
import tools.vitruv.methodologisttemplate.model.io.AutomationSystem;
import tools.vitruv.methodologisttemplate.model.io.FireDamper;

import tools.vitruv.methodologisttemplate.model.hvac.Model2Factory;
import tools.vitruv.methodologisttemplate.model.hvac.AirSystem;
import tools.vitruv.methodologisttemplate.model.hvac.Room;
import tools.vitruv.methodologisttemplate.model.hvac.Size;
import tools.vitruv.methodologisttemplate.model.hvac.Duct;
import tools.vitruv.methodologisttemplate.model.hvac.Position;

import mir.reactions.io2hvac.Io2hvacChangePropagationSpecification;


public class Test{

    
    public void insertFireDamperWithPositionThenDefineSizes(Path projectDir,
                                                            int roomWidth, int roomHeight, int roomLength,
                                                            int ductWidth, int ductHeight, int ductLength,
                                                            int ductX, int ductY, int ductZ,
                                                            int x, int y, int z) {
        // SYMBOLIC EXECUTION: These checks create path constraints when x,y,z are symbolic
        validatePosition(x, y, z, roomWidth, roomHeight, roomLength);

        var ui = new TestUserInteraction();
        ui.addNextTextInput(Integer.toString(x));
        ui.addNextTextInput(Integer.toString(y));
        ui.addNextTextInput(Integer.toString(z));
        
        InternalVirtualModel vsum = new VirtualModelBuilder()
                .withStorageFolder(projectDir)
                .withUserInteractorForResultProvider(new TestUserInteraction.ResultProvider(ui))
                // .withChangePropagationSpecifications(new Io2hvacChangePropagationSpecification())
                .buildAndInitialize();

        vsum.setChangePropagationMode(ChangePropagationMode.TRANSITIVE_CYCLIC);

        
        registerIoAutomationSystem(vsum, projectDir);
        insertIoFireDamper(vsum);


        defineHvacRoomAndDuctSizes(vsum, roomWidth, roomHeight, roomLength, ductWidth, ductHeight, ductLength, ductX, ductY, ductZ);

        
        try {
            Path outDir = projectDir.resolve("io2hvac-test-output");
            mergeAndSave(vsum, outDir, "vsum-merged.xmi");
        } catch (IOException e) {
            throw new RuntimeException("Could not persist VSUM result", e);
        }
    }

    /* ------------------------------------------------- helpers ------------------------------------------------- */

    
    private void registerIoAutomationSystem(VirtualModel vsum, Path projectDir) {
        CommittableView view = getDefaultView(vsum, List.of(AutomationSystem.class)).withChangeDerivingTrait();
        modifyView(view, v -> v.registerRoot(
                ModelFactory.eINSTANCE.createAutomationSystem(),
                URI.createFileURI(projectDir.resolve("example.io").toString())));
    }

    
    private void insertIoFireDamper(VirtualModel vsum) {
        CommittableView view = getDefaultView(vsum, List.of(AutomationSystem.class)).withChangeDerivingTrait();
        modifyView(view, v -> {
            AutomationSystem sys = v.getRootObjects(AutomationSystem.class).iterator().next();
            FireDamper fd = ModelFactory.eINSTANCE.createFireDamper();
            sys.getComponents().add(fd);
        });
    }


    private void defineHvacRoomAndDuctSizes(VirtualModel vsum,
                                            int roomWidth, int roomHeight, int roomLength,
                                            int ductWidth, int ductHeight, int ductLength,
                                            int ductX, int ductY, int ductZ) {
        CommittableView view = getDefaultView(vsum, List.of(AirSystem.class)).withChangeDerivingTrait();
        modifyView(view, v -> {
            // Get or create AirSystem
            AirSystem air;
            var airSystems = v.getRootObjects(AirSystem.class);
            if (airSystems.iterator().hasNext()) {
                air = airSystems.iterator().next();
            } else {
                // Create AirSystem if it doesn't exist (reactions not enabled)
                air = Model2Factory.eINSTANCE.createAirSystem();
                v.registerRoot(air, URI.createFileURI(
                    vsum.getFolder().resolve("hvac-system.hvac").toString()));
            }

            
            Room room = air.getRoom();
            if (room == null) {
                room = Model2Factory.eINSTANCE.createRoom();
                Size rsize = Model2Factory.eINSTANCE.createSize();
                rsize.setWidth(0); rsize.setHeight(0); rsize.setLength(0);
                room.setName("DefaultRoom");
                room.setSize(rsize);
                air.setRoom(room);
            }
            // Room.size
            if (room.getSize() == null) {
                room.setSize(Model2Factory.eINSTANCE.createSize());
            }
            room.getSize().setWidth(roomWidth);
            room.getSize().setHeight(roomHeight);
            room.getSize().setLength(roomLength);

            // Duct；
            Duct duct = air.getComponents().stream()
                    .filter(Duct.class::isInstance)
                    .map(Duct.class::cast)
                    .findFirst()
                    .orElseGet(() -> {
                        Duct d = Model2Factory.eINSTANCE.createDuct();
                        Size s = Model2Factory.eINSTANCE.createSize();
                        s.setWidth(0); s.setHeight(0); s.setLength(0);
                        d.setSize(s);
                        Position p = Model2Factory.eINSTANCE.createPosition();
                        p.setX(0); p.setY(0); p.setZ(0);
                        d.setPosition(p);
                        air.getComponents().add(d);
                        return d;
                    });

            if (duct.getSize() == null) {
                duct.setSize(Model2Factory.eINSTANCE.createSize());
            }
            duct.getSize().setWidth(ductWidth);
            duct.getSize().setHeight(ductHeight);
            duct.getSize().setLength(ductLength);

            // Set duct position
            if (duct.getPosition() == null) {
                duct.setPosition(Model2Factory.eINSTANCE.createPosition());
            }
            duct.getPosition().setX(ductX);
            duct.getPosition().setY(ductY);
            duct.getPosition().setZ(ductZ);

            // Set duct room reference
            duct.setLocatedIn(room);
        });
    }

   
    private View getDefaultView(VirtualModel vsum, Collection<Class<?>> rootTypes) {
        var selector = vsum.createSelector(ViewTypeFactory.createIdentityMappingViewType("default"));
        selector.getSelectableElements().stream()
                .filter(e -> rootTypes.stream().anyMatch(t -> t.isInstance(e)))
                .forEach(e -> selector.setSelected(e, true));
        return selector.createView();
    }

    
    private void modifyView(CommittableView view, Consumer<CommittableView> change) {
        change.accept(view);
        view.commitChanges();
    }

    
    /**
     * Validate duct position within room bounds.
     * When x, y, z are symbolic (tagged by Galette), these comparisons create path constraints
     * that Green solver can analyze to generate test cases automatically.
     */
    private void validatePosition(int x, int y, int z, int roomWidth, int roomHeight, int roomLength) {
        // X-axis validation - creates constraint: 0 <= x <= roomWidth
        if (x < 0) {
            System.out.println("WARNING: X position " + x + " is negative (min: 0)");
        }
        if (x > roomWidth) {
            System.out.println("WARNING: X position " + x + " exceeds room width (max: " + roomWidth + ")");
        }

        // Y-axis validation - creates constraint: 0 <= y <= roomHeight
        if (y < 0) {
            System.out.println("WARNING: Y position " + y + " is negative (min: 0)");
        }
        if (y > roomHeight) {
            System.out.println("WARNING: Y position " + y + " exceeds room height (max: " + roomHeight + ")");
        }

        // Z-axis validation - creates constraint: 0 <= z <= roomLength
        if (z < 0) {
            System.out.println("WARNING: Z position " + z + " is negative (min: 0)");
        }
        if (z > roomLength) {
            System.out.println("WARNING: Z position " + z + " exceeds room length (max: " + roomLength + ")");
        }

        // Additional constraint: check if position is in a "safe zone" (center quarter of room)
        int centerX = roomWidth / 2;
        int centerY = roomHeight / 2;
        int centerZ = roomLength / 2;
        int safeRadius = Math.min(Math.min(roomWidth, roomHeight), roomLength) / 4;

        boolean inSafeZone = (Math.abs(x - centerX) < safeRadius) &&
                            (Math.abs(y - centerY) < safeRadius) &&
                            (Math.abs(z - centerZ) < safeRadius);

        if (inSafeZone) {
            System.out.println("INFO: Position is in safe zone (center region)");
        } else {
            System.out.println("INFO: Position is near room boundaries");
        }
    }

    private static void mergeAndSave(InternalVirtualModel vm, Path outDir, String fileName) throws IOException {
        Files.createDirectories(outDir);
        ResourceSet rs = new ResourceSetImpl();
        URI mergedUri = URI.createFileURI(outDir.resolve(fileName).toString());
        Resource merged = rs.createResource(mergedUri);
        for (Resource src : vm.getViewSourceModels()) {
            for (EObject obj : src.getContents()) {
                merged.getContents().add(EcoreUtil.copy(obj));
            }
        }
        Map<String, Object> opts = Map.of(
                XMLResource.OPTION_ENCODING, "UTF-8",
                XMLResource.OPTION_FORMATTED, Boolean.TRUE,
                XMLResource.OPTION_SCHEMA_LOCATION, Boolean.TRUE
        );
        merged.save(opts);
    }
}
