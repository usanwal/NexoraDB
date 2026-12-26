package com.nexora;

import com.nexora.checkpoint.CheckpointManager;
import com.nexora.graph.Node;
import com.nexora.graph.Property;
import com.nexora.pagecache.PageCache;
import com.nexora.storage.DiskStorage;
import com.nexora.storage.StorageEngine;
import com.nexora.transaction.Transaction;

import java.io.IOException;
import java.nio.file.Path;

public class NexoraDB {

    public static void main(String[] args) throws IOException {

        StorageEngine storageEngine = new StorageEngine();

        System.out.println("NexoraDB initialized");

        PageCache pageCache = storageEngine.getPageCache();

        System.out.println("Page cache initialized");

        // Create transaction
        Transaction transaction = new Transaction(storageEngine);

        for (int i = 0; i < 100; i++) {

            Property[] properties = {
                    new Property("age", String.valueOf(20 + i % 30)),
                    new Property("city", "Haldwani"),
                    new Property("department", "Engineering"),
                    new Property("email", "user" + i + "@example.com"),
                    new Property("active", "true")
            };

            Node node = transaction.createNode(
                    "Employee" + i,
                    properties
            );
        }

        CheckpointManager checkpointManager = new CheckpointManager(pageCache, storageEngine);
        checkpointManager.flush();
        checkpointManager.emptyPageCache();

        System.out.println("Nodes created!");

        Node node = transaction.readByNodeId(4);

        System.out.println("read by node id completed !");

        Node node1 = new Node();

        node1.setName("Employee88");

        Node node2 = transaction.readByNode(node1);

        System.out.println("node is " +node2.getName() +" id is  " +node2.getId());




    }
}