import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;

public class Main {
    public static void main(String[] args) {

        try {

            // 1️⃣ Init CloudSim
            int numUsers = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            CloudSim.init(numUsers, calendar, traceFlag);

            // 2️⃣ Datacenter
            Datacenter datacenter = createDatacenter("Datacenter_0");
            System.out.println("Datacenter created!");

            // 3️⃣ Broker
            DatacenterBroker broker = new DatacenterBroker("Broker_0");
            int brokerId = broker.getId();
            System.out.println("Broker created!");

            // 4 انشاء vm
            List<Vm> vmList = new ArrayList<>();

            for (int i = 0; i < 2; i++) {
                Vm vm = new Vm(
                        i,
                        brokerId,
                        1000,
                        1,
                        1024,
                        1000,
                        10000,
                        "Xen",
                        // مزااالت  TimeShared
//                        new CloudletSchedulerSpaceShared()
                        new CloudletSchedulerTimeShared()
                );

                vmList.add(vm);
            }

            broker.submitVmList(vmList);

            System.out.println("2 VMs created!");

            // 5 cloudlet
            List<Cloudlet> cloudletList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {

                Cloudlet cloudlet = new Cloudlet(
                        i,
                        400000,
                        1,
                        300,
                        300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull()
                );

                cloudlet.setUserId(brokerId);

                cloudletList.add(cloudlet);
            }

            broker.submitCloudletList(cloudletList);

            System.out.println("5 Cloudlets created!");



            // 7️start Simulation
            CloudSim.startSimulation();

            CloudSim.stopSimulation();

            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            printCloudletList(resultList);

            System.out.println("Simulation finished!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
   // دالة الطباعة نتاع جدول
    private static void printCloudletList(List<Cloudlet> list) {

        String indent = "    ";
        System.out.println("\n========== OUTPUT ==========");
        System.out.println("Cloudlet ID" + indent + "STATUS" + indent +
                "VM ID" + indent + "Start Time" + indent + "Finish Time");

        for (Cloudlet cloudlet : list) {

            System.out.print(indent + cloudlet.getCloudletId() + indent);

            if (cloudlet.getStatus() == Cloudlet.SUCCESS) {
                System.out.print("SUCCESS");

                System.out.println(indent + indent +
                        cloudlet.getVmId() +
                        indent + indent +
                        cloudlet.getExecStartTime() +
                        indent + indent +
                        cloudlet.getFinishTime());
            }
        }
    }
   //لي خدمنا بيها سيرفر نتاعنا
    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();
        //
        for (int i = 0; i < 2; i++) {

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(1000)));

            Host host = new Host(
                    i,
                    new RamProvisionerSimple(2048),
                    new BwProvisionerSimple(10000),
                    1000000,
                    peList,
                    new VmSchedulerTimeShared(peList)
            );

            hostList.add(host);
        }

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";
        double time_zone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                arch, os, vmm,
                hostList,
                time_zone,
                cost,
                costPerMem,
                costPerStorage,
                costPerBw
        );

        try {
            return new Datacenter(
                    name,
                    characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new ArrayList<>(),
                    0
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}