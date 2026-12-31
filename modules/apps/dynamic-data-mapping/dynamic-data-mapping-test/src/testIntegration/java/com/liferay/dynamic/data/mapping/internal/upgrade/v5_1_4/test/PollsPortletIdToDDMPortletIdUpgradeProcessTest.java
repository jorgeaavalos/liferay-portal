/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.upgrade.v5_1_4.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.dynamic.data.mapping.constants.DDMPortletKeys;
import com.liferay.portal.kernel.cache.MultiVMPool;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.DBManagerUtil;
import com.liferay.portal.kernel.model.ResourceAction;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.ResourceActionLocalService;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.upgrade.registry.UpgradeStepRegistrator;
import com.liferay.portal.upgrade.test.util.UpgradeTestUtil;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Jorge Avalos
 */
@RunWith(Arquillian.class)
public class PollsPortletIdToDDMPortletIdUpgradeProcessTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@After
	public void tearDown() throws Exception {
		if (_resourceAction == null) {
			return;
		}

		DB db = DBManagerUtil.getDB();

		db.runSQL(
			"delete from ResourceAction where resourceActionId = " +
				_resourceAction.getResourceActionId());

		_multiVMPool.clear();

		_resourceActionLocalService.invalidate();
	}

	@Test
	public void testUpgrade() throws Exception {
		Map<String, Long> bitwiseValues = _getBitwiseValues();

		Assert.assertFalse(
			bitwiseValues.containsKey(ActionKeys.ACCESS_IN_CONTROL_PANEL));

		_resourceAction = _resourceActionLocalService.addResourceAction(
			"com_liferay_polls_web_portlet_PollsDisplayPortlet",
			ActionKeys.ACCESS_IN_CONTROL_PANEL,
			bitwiseValues.get(ActionKeys.ADD_TO_PAGE));

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				_CLASS_NAME, LoggerTestUtil.OFF)) {

			UpgradeProcess upgradeProcess = UpgradeTestUtil.getUpgradeStep(
				_upgradeStepRegistrator, _CLASS_NAME);

			upgradeProcess.upgrade();

			_multiVMPool.clear();
		}

		Assert.assertEquals(bitwiseValues, _getBitwiseValues());
	}

	private Map<String, Long> _getBitwiseValues() {
		Map<String, Long> bitwiseValues = new HashMap<>();

		for (ResourceAction resourceAction :
				_resourceActionLocalService.getResourceActions(
					DDMPortletKeys.DYNAMIC_DATA_MAPPING_FORM)) {

			bitwiseValues.put(
				resourceAction.getActionId(), resourceAction.getBitwiseValue());
		}

		return bitwiseValues;
	}

	private static final String _CLASS_NAME =
		"com.liferay.dynamic.data.mapping.internal.upgrade.v5_1_4." +
			"PollsPortletIdToDDMPortletIdUpgradeProcess";

	@Inject
	private MultiVMPool _multiVMPool;

	private ResourceAction _resourceAction;

	@Inject
	private ResourceActionLocalService _resourceActionLocalService;

	@Inject(
		filter = "component.name=com.liferay.dynamic.data.mapping.internal.upgrade.registry.DDMServiceUpgradeStepRegistrator"
	)
	private UpgradeStepRegistrator _upgradeStepRegistrator;

}