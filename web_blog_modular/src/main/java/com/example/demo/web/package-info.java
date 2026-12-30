/** Tầng giao diện: controller và form. Được phụ thuộc vào mọi module nghiệp vụ. */
@ApplicationModule(allowedDependencies = {"user", "topic", "article"})
package com.example.demo.web;

import org.springframework.modulith.ApplicationModule;
