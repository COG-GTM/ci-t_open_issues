package com.ciandt.techgallery.service;

import static org.junit.Assert.assertEquals;

import com.google.appengine.api.users.User;
import com.google.appengine.tools.development.testing.LocalDatastoreServiceTestConfig;
import com.google.appengine.tools.development.testing.LocalServiceTestHelper;

import com.googlecode.objectify.Objectify;
import com.googlecode.objectify.ObjectifyService;
import com.googlecode.objectify.Ref;
import com.googlecode.objectify.util.Closeable;

import com.ciandt.techgallery.ofy.OfyService;
import com.ciandt.techgallery.persistence.model.Endorsement;
import com.ciandt.techgallery.persistence.model.Skill;
import com.ciandt.techgallery.persistence.model.TechGalleryUser;
import com.ciandt.techgallery.persistence.model.Technology;
import com.ciandt.techgallery.service.impl.EndorsementServiceImpl;
import com.ciandt.techgallery.service.model.EndorsementsGroupedByEndorsedTransient;
import com.ciandt.techgallery.service.model.ShowEndorsementsResponse;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * Checks the endorsed users' skills returned by getEndorsementsByTech.
 */
public class EndorsementSkillLookupTest {

  private final LocalServiceTestHelper helper =
      new LocalServiceTestHelper(new LocalDatastoreServiceTestConfig());

  private Closeable session;

  /**
   * Starts the local datastore and an Objectify session.
   */
  @Before
  public void setUp() {
    helper.setUp();
    new OfyService();
    session = ObjectifyService.begin();
  }

  /**
   * Closes the Objectify session and the local datastore.
   */
  @After
  public void tearDown() {
    session.close();
    helper.tearDown();
  }

  @Test
  public void returnsFirstActiveSkillOfTheTechnologyPerEndorsedUser() throws Exception {
    final Objectify ofy = ObjectifyService.ofy();
    final Technology tech = technology("tech");
    final Technology other = technology("other");
    final TechGalleryUser rated = user(1L, "rated");
    final TechGalleryUser twice = user(2L, "twice");
    final TechGalleryUser unrated = user(3L, "unrated");
    final TechGalleryUser endorser = user(4L, "endorser");
    ofy.save().entities(tech, other, rated, twice, unrated, endorser).now();
    ofy.save().entities(endorsement(10L, rated, endorser, tech),
        endorsement(11L, twice, endorser, tech), endorsement(12L, unrated, endorser, tech),
        skill(20L, rated, tech, 4, true), skill(21L, rated, other, 1, true),
        skill(22L, twice, tech, 5, false), skill(23L, twice, tech, 2, true),
        skill(24L, twice, tech, 3, true), skill(25L, unrated, other, 5, true)).now();

    final ShowEndorsementsResponse response =
        (ShowEndorsementsResponse) EndorsementServiceImpl.getInstance().getEndorsementsByTech(
            "tech", new User("endorser@example.test", "example.test", "g4"));

    final Map<String, Integer> skills = new HashMap<String, Integer>();
    for (final EndorsementsGroupedByEndorsedTransient grouped : response.getEndorsements()) {
      skills.put(grouped.getEndorsed().getName(), grouped.getEndorsedSkill());
    }
    assertEquals(3, skills.size());
    assertEquals(Integer.valueOf(4), skills.get("rated"));
    assertEquals(Integer.valueOf(2), skills.get("twice"));
    assertEquals(Integer.valueOf(0), skills.get("unrated"));
  }

  private static Technology technology(String id) {
    final Technology tech = new Technology();
    tech.setId(id);
    tech.setName(id);
    tech.setActive(true);
    return tech;
  }

  private static TechGalleryUser user(Long id, String name) {
    final TechGalleryUser user = new TechGalleryUser();
    user.setId(id);
    user.setName(name);
    user.setGoogleId("g" + id);
    return user;
  }

  private static Endorsement endorsement(Long id, TechGalleryUser endorsed,
      TechGalleryUser endorser, Technology tech) {
    final Endorsement endorsement = new Endorsement();
    endorsement.setId(id);
    endorsement.setEndorsed(Ref.create(endorsed));
    endorsement.setEndorser(Ref.create(endorser));
    endorsement.setTechnology(Ref.create(tech));
    endorsement.setActive(true);
    return endorsement;
  }

  private static Skill skill(Long id, TechGalleryUser user, Technology tech, int value,
      boolean active) {
    final Skill skill = new Skill();
    skill.setId(id);
    skill.setTechGalleryUser(Ref.create(user));
    skill.setTechnology(Ref.create(tech));
    skill.setValue(value);
    skill.setActive(active);
    return skill;
  }
}
